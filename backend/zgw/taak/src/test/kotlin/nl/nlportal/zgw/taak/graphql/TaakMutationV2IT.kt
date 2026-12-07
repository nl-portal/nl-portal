/*
 * Copyright 2015-2023 Ritense BV, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package nl.nlportal.zgw.taak.graphql

import com.fasterxml.jackson.databind.JsonNode
import nl.nlportal.commonground.authentication.WithBurgerUser
import nl.nlportal.zgw.objectenapi.autoconfiguration.ObjectsApiClientConfig
import nl.nlportal.zgw.taak.TestHelper
import nl.nlportal.zgw.taak.TestHelper.verifyOnlyDataExists
import nl.nlportal.zgw.taak.domain.TaakStatus
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureHttpGraphQlTester
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.graphql.test.tester.HttpGraphQlTester
import org.springframework.http.MediaType
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.concurrent.CopyOnWriteArrayList

@SpringBootTest
@AutoConfigureHttpGraphQlTester
@AutoConfigureWebTestClient(timeout = "36000")
@TestInstance(PER_CLASS)
@Tag("integration")
internal class TaakMutationV2IT(
    @Autowired private val httpGraphQlTester: HttpGraphQlTester,
    @Autowired private val objectsApiClientConfig: ObjectsApiClientConfig,
) {
    lateinit var server: MockWebServer

    @Autowired
    private lateinit var updateTaakPayloadV2: String

    @BeforeEach
    internal fun setUp() {
        server = MockWebServer()
        setupMockObjectsApiServer()
        server.start()
        objectsApiClientConfig.properties.url = server.url("/").toUri()
    }

    @AfterEach
    internal fun tearDown() {
        server.shutdown()
    }

    @Test
    @WithBurgerUser("569312863")
    fun `should submit Taak for burger`() {
        val responseBody =
            httpGraphQlTester
                .document(updateTaakPayloadV2)
                .execute()
                .errors()
                .verify()
                .path("submitTaakV2")
                .entity(JsonNode::class.java)
                .get()

        assertEquals("58fad5ab-dc2f-11ec-9075-f22a405ce708", responseBody.get("id")?.textValue())
        assertEquals(TaakStatus.OPEN.toString(), responseBody.get("status")?.textValue())
        assertEquals("2023-09-20T18:25:43.524", responseBody.get("verloopdatum")?.textValue())
        assertEquals("http://localhost:8010/api/v2/objects/4e40fb4c-a29a-4e48-944b-c34a1ff6c8f4", responseBody.requiredAt("/portaalformulier/formulier/value")?.textValue())
        assertEquals("Jan", responseBody.requiredAt("/portaalformulier/data/voornaam")?.textValue())
    }

    @Test
    @WithBurgerUser("569312864")
    fun `should unauthorized submit Taak for burger`() {
        httpGraphQlTester
            .document(updateTaakPayloadV2)
            .execute()
            .errors()
    }

    @Test
    @WithBurgerUser("569312863")
    fun `should not submit url Taak`() {
        assertSubmitRejected(URL_TAAK_ID)
    }

    @Test
    @WithBurgerUser("569312863")
    fun `should not submit ogonebetaling Taak`() {
        assertSubmitRejected(OGONEBETALING_TAAK_ID)
    }

    private fun assertSubmitRejected(taakId: String) {
        httpGraphQlTester
            .document(updateTaakPayloadV2.replace(FORM_TAAK_ID, taakId))
            .execute()
            .errors()
            .satisfy { assertTrue(it.isNotEmpty()) }

        assertTrue(receivedRequests.any { it == "GET /api/v2/objects/$taakId" })
        assertTrue(receivedRequests.none { it.startsWith("PUT ") || it.startsWith("PATCH ") })
    }

    fun setupMockObjectsApiServer() {
        receivedRequests.clear()
        val dispatcher: Dispatcher =
            object : Dispatcher() {
                @Throws(InterruptedException::class)
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val path = request.path?.substringBefore('?')
                    val queryParams = request.path?.substringAfter('?')?.split('&') ?: emptyList()
                    receivedRequests.add(request.method + " " + path)
                    val response =
                        when (request.method + " " + path) {
                            "GET /api/v2/objects" -> {
                                if (queryParams.any { it.contains("identificatie__value__exact__569312863") }) {
                                    TestHelper.mockResponseFromFile("/data/get-bsn-task-list-v2.json")
                                } else if (queryParams.any { it.contains("identificatie__value__exact__569312863") }) {
                                    TestHelper.mockResponseFromFile("/data/get-bsn-task-list-unauthorized-v2.json")
                                } else {
                                    MockResponse().setResponseCode(404)
                                }
                            }
                            "GET /api/v2/objects/58fad5ab-dc2f-11ec-9075-f22a405ce708" -> {
                                TestHelper.mockResponseFromFile("/data/put-objectsapi-task-response-v2.json")
                            }
                            "PUT /api/v2/objects/58fad5ab-dc2f-11ec-9075-f22a405ce708" -> {
                                TestHelper.mockResponseFromFile("/data/put-objectsapi-task-response-v2.json")
                            }
                            "GET /api/v2/objects/$URL_TAAK_ID" -> {
                                TestHelper.mockResponseFromFile("/data/get-url-taskv2.json")
                            }
                            "GET /api/v2/objects/$OGONEBETALING_TAAK_ID" -> {
                                TestHelper.mockResponseFromFile("/data/get-ogonebetaling-taskv2.json")
                            }

                            else -> MockResponse().setResponseCode(404)
                        }
                    return response
                }
            }
        server.dispatcher = dispatcher
    }

    private val receivedRequests = CopyOnWriteArrayList<String>()

    companion object {
        private const val FORM_TAAK_ID = "58fad5ab-dc2f-11ec-9075-f22a405ce708"
        private const val URL_TAAK_ID = "58fad5ab-dc2f-11ec-9075-f22a405ce709"
        private const val OGONEBETALING_TAAK_ID = "58fad5ab-dc2f-11ec-9075-f22a405ce710"
    }
}
