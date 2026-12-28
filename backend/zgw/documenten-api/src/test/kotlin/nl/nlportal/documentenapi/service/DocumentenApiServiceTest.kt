/*
 * Copyright 2015-2023 Den Haag, Ritense, the Netherlands.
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
package nl.nlportal.documentenapi.service

import java.net.URI
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import nl.nlportal.documentenapi.client.DocumentApisConfig
import nl.nlportal.documentenapi.client.DocumentenApiClient
import nl.nlportal.documentenapi.domain.Document
import nl.nlportal.documentenapi.domain.DocumentStatus
import nl.nlportal.documentenapi.domain.PostEnkelvoudiginformatieobjectRequest
import nl.nlportal.documentenapi.domain.Vertrouwelijkheid.OPENBAAR
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import tools.jackson.module.kotlin.jacksonObjectMapper

@ExperimentalCoroutinesApi
@SpringBootTest
internal class DocumentenApiServiceTest(
    @Autowired private var documentApisConfig: DocumentApisConfig,
) {
    var documentenApiClient: DocumentenApiClient = mock()
    var documentenApiService: DocumentenApiService = DocumentenApiService(documentenApiClient, documentApisConfig.properties)

    @Test
    fun `should find single document by UUID`() =
        runTest {
            val documentId = UUID.randomUUID()

            whenever(documentenApiClient.getDocument(documentId, "localhost")).thenReturn(
                getTestDocument(null),
            )

            val document = documentenApiService.getDocument(documentId, "localhost")

            verify(documentenApiClient, times(1)).getDocument(documentId, "localhost")

            assertDocumentReturned(document)
        }

    @Test
    fun `should find single document by URI String`() =
        runTest {
            val documentId = UUID.randomUUID()
            val documentURI = URI.create("https://example-documentapi.org/documenten/api/v1/$documentId").toASCIIString()

            whenever(documentenApiClient.getDocument(documentId, "example-documentapi")).thenReturn(
                getTestDocument(null),
            )

            val document = documentenApiService.getDocument(documentURI)

            verify(documentenApiClient, times(1)).getDocument(documentId, "example-documentapi")

            assertDocumentReturned(document)
        }

    @Test
    fun `should pass beschrijving through to the Documenten API request`() =
        runTest {
            val request = uploadDocumentAndCaptureRequest("Kopie identiteitsbewijs partner")

            assertEquals("Kopie identiteitsbewijs partner", request.beschrijving)
        }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = ["", "   "])
    fun `should leave beschrijving out of the Documenten API request when empty`(beschrijving: String?) =
        runTest {
            val request = uploadDocumentAndCaptureRequest(beschrijving)

            assertNull(request.beschrijving)
            assertFalse(jacksonObjectMapper().writeValueAsString(request).contains("beschrijving"))
        }

    private suspend fun uploadDocumentAndCaptureRequest(beschrijving: String?): PostEnkelvoudiginformatieobjectRequest {
        whenever(documentenApiClient.postDocument(any(), any(), eq("openzaak"))).thenReturn(getTestDocument(null))

        documentenApiService.uploadDocument(
            content = "hello".toByteArray(),
            filename = "hello.txt",
            beschrijving = beschrijving,
        )

        val requestCaptor = argumentCaptor<PostEnkelvoudiginformatieobjectRequest>()
        verify(documentenApiClient).postDocument(requestCaptor.capture(), any(), eq("openzaak"))
        return requestCaptor.firstValue
    }

    @Test
    fun `should upload document with document api`() =
        runTest {
            val documentapi = "example-documentapi"
            documentenApiService.uploadDocument(
                content = "hello".toByteArray(),
                filename = "hello.txt",
                documentapi = documentapi,
            )

            val requestCaptor = argumentCaptor<PostEnkelvoudiginformatieobjectRequest>()
            verify(documentenApiClient).postDocument(requestCaptor.capture(), any(), eq(documentapi))
            val request = requestCaptor.firstValue

            assertTrue(jacksonObjectMapper().writeValueAsString(request).contains(documentapi))
        }

    @Test
    fun `should upload document with informatieobjecttype`() =
        runTest {
            val documentapi = "example-informatieobjecttype"
            documentenApiService.uploadDocument(
                content = "hello".toByteArray(),
                filename = "hello.txt",
                informatieobjecttype = "http://example-informatieobjecttype.org/catalogi/api/v1/informatieobjecttypen/00000001",
            )

            val requestCaptor = argumentCaptor<PostEnkelvoudiginformatieobjectRequest>()
            verify(documentenApiClient).postDocument(requestCaptor.capture(), any(), eq(documentapi))
            val request = requestCaptor.firstValue

            assertTrue(jacksonObjectMapper().writeValueAsString(request).contains(documentapi))
        }

    @Test
    fun `should upload document default document api`() =
        runTest {
            val documentapi = "openzaak"
            documentenApiService.uploadDocument(
                content = "hello".toByteArray(),
                filename = "hello.txt",
            )

            val requestCaptor = argumentCaptor<PostEnkelvoudiginformatieobjectRequest>()
            verify(documentenApiClient).postDocument(requestCaptor.capture(), any(), eq(documentapi))
            val request = requestCaptor.firstValue

            assertFalse(jacksonObjectMapper().writeValueAsString(request).contains(documentapi))
        }

    private fun getTestDocument(status: DocumentStatus?): Document =
        Document(
            "http://example.com/enkelvoudiginformatieobjecten/0727b025-eaae-4587-a375-3fe671a19dd8",
            "identificatie",
            "2020-04-17",
            "titel",
            "text/plain",
            "bestandsnaam.txt",
            123,
            status,
            OPENBAAR,
        )

    private fun assertDocumentReturned(document: Document) {
        assertEquals(
            "http://example.com/enkelvoudiginformatieobjecten/0727b025-eaae-4587-a375-3fe671a19dd8",
            document.url,
        )
        assertEquals("identificatie", document.identificatie)
        assertEquals("2020-04-17", document.creatiedatum)
        assertEquals("titel", document.titel)
        assertEquals("text/plain", document.formaat)
        assertEquals("bestandsnaam.txt", document.bestandsnaam)
        assertEquals(123, document.bestandsomvang)
    }
}