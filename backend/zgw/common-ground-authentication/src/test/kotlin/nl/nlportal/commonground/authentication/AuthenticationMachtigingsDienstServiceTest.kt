/*
 * Copyright 2015-2026 Den Haag, Ritense, the Netherlands.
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
package nl.nlportal.commonground.authentication

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.io.DefaultResourceLoader
import org.springframework.security.oauth2.jwt.Jwt
import java.util.UUID

internal class AuthenticationMachtigingsDienstServiceTest {
    @Test
    fun `missing resource denies a mandated bedrijf`() {
        val service = service(resourceUrl = "classpath:does-not-exist.json")
        val authentication = bedrijf(WMO_DIENST)

        assertDenied(service, authentication)
    }

    @Test
    fun `malformed resource denies a mandated bedrijf`() {
        val service = service(resourceUrl = "classpath:malformed-machtigingsdiensten.json")
        val authentication = bedrijf(WMO_DIENST)

        assertDenied(service, authentication)
    }

    @Test
    fun `load failure denies an empty mandate claim`() {
        val service = service(resourceUrl = "classpath:does-not-exist.json")
        val authentication = bedrijfWithClaim(emptyList<String>())

        assertDenied(service, authentication)
    }

    @Test
    fun `load failure denies even when unknown diensten are allowed`() {
        val service = service(resourceUrl = "classpath:does-not-exist.json", allowUnknownDiensten = true)
        val authentication = bedrijf(WMO_DIENST)

        assertDenied(service, authentication)
    }

    @Test
    fun `load failure leaves users without a mandate unrestricted`() {
        val service = service(resourceUrl = "classpath:does-not-exist.json", allMachtigingUuid = ALL_DIENST)

        assertUnrestricted(service, JwtBuilder().aanvragerKvk(KVK).buildBedrijfAuthentication())
        assertUnrestricted(service, bedrijf(ALL_DIENST.toString()))
        assertUnrestricted(service, JwtBuilder().aanvragerBsn("999990755").buildBurgerAuthentication())
    }

    @Test
    fun `matched dienst restricts to its types`() {
        val service = service()
        val authentication = bedrijf(WMO_DIENST)

        assertEquals(listOf(ZAAKTYPE_A, ZAAKTYPE_B), service.zaakTypes(authentication))
        assertEquals(listOf("WMO"), service.taakTypes(authentication))
        assertTrue(service.isAllowedZaakType(authentication, ZAAKTYPE_A))
        assertFalse(service.isAllowedZaakType(authentication, ZAAKTYPE_C))
        assertTrue(service.isAllowedZaakTypes(authentication, listOf(ZAAKTYPE_A, ZAAKTYPE_C)))
        assertFalse(service.isAllowedZaakTypes(authentication, listOf(ZAAKTYPE_C)))
        assertTrue(service.isAllowedTaakType(authentication, "WMO"))
        assertFalse(service.isAllowedTaakType(authentication, "RMWA"))
    }

    @Test
    fun `matched dienst without taak types leaves taken unrestricted`() {
        val service = service()
        val authentication = bedrijf(ZAKEN_DIENST)

        assertEquals(listOf(ZAAKTYPE_C), service.zaakTypes(authentication))
        assertNull(service.taakTypes(authentication))
        assertTrue(service.isAllowedTaakType(authentication, "RMWA"))
    }

    @Test
    fun `unknown dienst is denied`() {
        val service = service()
        val authentication = bedrijf(UNKNOWN_DIENST)

        assertDenied(service, authentication)
    }

    @Test
    fun `empty mandate claim is denied`() {
        val service = service()
        val authentication = bedrijfWithClaim(emptyList<String>())

        assertDenied(service, authentication)
    }

    @Test
    fun `unknown dienst is unrestricted when unknown diensten are allowed`() {
        val service = service(allowUnknownDiensten = true)

        assertUnrestricted(service, bedrijf(UNKNOWN_DIENST))
        assertUnrestricted(service, bedrijfWithClaim(emptyList<String>()))
    }

    @Test
    fun `unknown dienst next to a matched dienst gives the matched dienst types`() {
        listOf(false, true).forEach { allowUnknownDiensten ->
            val service = service(allowUnknownDiensten = allowUnknownDiensten)
            val authentication = bedrijfWithClaim(listOf(UNKNOWN_DIENST, WMO_DIENST))

            assertEquals(listOf(ZAAKTYPE_A, ZAAKTYPE_B), service.zaakTypes(authentication))
            assertEquals(listOf("WMO"), service.taakTypes(authentication))
        }
    }

    @Test
    fun `unknown dienst is denied when diensten come from configurations only`() {
        val service =
            AuthenticationMachtigingsDienstService(
                AuthenticationMachtigingsDienstConfig(
                    configurations = listOf(AuthenticationMachtigingsDienst(uuid = UUID.fromString(WMO_DIENST), naam = "WMO", zaakTypes = listOf(ZAAKTYPE_A))),
                ),
                DefaultResourceLoader(),
            )

        assertEquals(listOf(ZAAKTYPE_A), service.zaakTypes(bedrijf(WMO_DIENST)))
        assertDenied(service, bedrijf(UNKNOWN_DIENST))
    }

    @Test
    fun `product types follow the same mandate rules`() {
        val service = service()

        assertEquals(emptyList<UUID>(), service.productTypes(bedrijf(UNKNOWN_DIENST)))
        assertFalse(service.isAllowedProductType(bedrijf(UNKNOWN_DIENST), PRODUCTTYPE))
        assertEquals(emptyList<UUID>(), service.filterAllowedProductTypes(bedrijf(UNKNOWN_DIENST), listOf(PRODUCTTYPE)))
        assertNull(service.productTypes(bedrijf(WMO_DIENST)))
        assertTrue(service.isAllowedProductType(bedrijf(WMO_DIENST), PRODUCTTYPE))
    }

    @Test
    fun `without resource url a mandate is unrestricted`() {
        val service = service(resourceUrl = null)

        assertUnrestricted(service, bedrijf(UNKNOWN_DIENST))
    }

    @Test
    fun `filterAllowedZaakTypes keeps only allowed zaaktypes`() {
        val service = service()

        assertEquals(
            listOf(ZAAKTYPE_A),
            service.filterAllowedZaakTypes(bedrijf(WMO_DIENST), listOf(ZAAKTYPE_A, ZAAKTYPE_C)),
        )
        assertEquals(emptyList<UUID>(), service.filterAllowedZaakTypes(bedrijf(WMO_DIENST), listOf(ZAAKTYPE_C)))
        assertEquals(emptyList<UUID>(), service.filterAllowedZaakTypes(bedrijf(UNKNOWN_DIENST), listOf(ZAAKTYPE_A)))
        assertEquals(
            listOf(ZAAKTYPE_A, ZAAKTYPE_C),
            service.filterAllowedZaakTypes(JwtBuilder().aanvragerKvk(KVK).buildBedrijfAuthentication(), listOf(ZAAKTYPE_A, ZAAKTYPE_C)),
        )
    }

    private fun assertDenied(
        service: AuthenticationMachtigingsDienstService,
        authentication: CommonGroundAuthentication,
    ) {
        assertEquals(emptyList<UUID>(), service.zaakTypes(authentication))
        assertEquals(emptyList<String>(), service.taakTypes(authentication))
        assertFalse(service.isAllowedZaakType(authentication, ZAAKTYPE_A))
        assertFalse(service.isAllowedZaakTypes(authentication, listOf(ZAAKTYPE_A)))
        assertFalse(service.isAllowedTaakType(authentication, "WMO"))
    }

    private fun assertUnrestricted(
        service: AuthenticationMachtigingsDienstService,
        authentication: CommonGroundAuthentication,
    ) {
        assertNull(service.zaakTypes(authentication))
        assertNull(service.taakTypes(authentication))
        assertTrue(service.isAllowedZaakType(authentication, ZAAKTYPE_C))
        assertTrue(service.isAllowedZaakTypes(authentication, listOf(ZAAKTYPE_C)))
        assertTrue(service.isAllowedTaakType(authentication, "RMWA"))
    }

    private fun service(
        resourceUrl: String? = "classpath:machtigingsdiensten.json",
        allMachtigingUuid: UUID? = null,
        allowUnknownDiensten: Boolean = false,
    ) = AuthenticationMachtigingsDienstService(
        AuthenticationMachtigingsDienstConfig(
            resourceUrl = resourceUrl,
            allMachtigingUuid = allMachtigingUuid,
            allowUnknownDiensten = allowUnknownDiensten,
        ),
        DefaultResourceLoader(),
    )

    private fun bedrijf(machtigingsDienst: String) = JwtBuilder().aanvragerKvk(KVK).machtingDienstKvk(machtigingsDienst).buildBedrijfAuthentication()

    private fun bedrijfWithClaim(machtigingsDiensten: List<String>): BedrijfAuthentication {
        val jwt =
            Jwt
                .withTokenValue("token")
                .header("alg", "none")
                .claim(AANVRAGER_KEY, mapOf(KVK_NUMMER_KEY to KVK))
                .claim(MACHTIGINGSDIENST_KEY, machtigingsDiensten)
                .build()
        return BedrijfAuthentication(jwt, emptyList())
    }

    companion object {
        private const val KVK = "14127293"
        private const val WMO_DIENST = "dd95bdee-c493-4757-bae3-fe0a5b5063f8"
        private const val ZAKEN_DIENST = "0781d1a1-0000-0000-0000-000000000002"
        private const val UNKNOWN_DIENST = "0781d1a1-0000-0000-0000-00000000ffff"
        private val ALL_DIENST = UUID.fromString("0781d1a1-0000-0000-0000-000000000aaa")
        private val ZAAKTYPE_A = UUID.fromString("496f51fd-ccdb-406e-805a-e7602ae78a2b")
        private val ZAAKTYPE_B = UUID.fromString("7d9cd6c2-8147-46f2-9ae9-c67e8213c300")
        private val ZAAKTYPE_C = UUID.fromString("744ca059-f412-49d4-8963-5800e4afd486")
        private val PRODUCTTYPE = UUID.fromString("0781d1a1-0000-0000-0000-0000000000b1")
    }
}