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
package nl.nlportal.commonground.authentication

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import java.util.UUID
import nl.nlportal.core.util.Mapper
import org.springframework.core.io.ResourceLoader
import tools.jackson.core.type.TypeReference

class AuthenticationMachtigingsDienstService(
    val authenticationMachtingsDienstConfig: AuthenticationMachtigingsDienstConfig,
    resourceLoader: ResourceLoader,
) {
    private var authenticationMachtingsDiensten: MutableList<AuthenticationMachtigingsDienst> = mutableListOf()

    @Deprecated(
        "Use authenticationMachtingsDiensten",
        ReplaceWith("authenticationMachtingsDiensten"),
        DeprecationLevel.WARNING,
    )
    var authenticationMachtingDiensten: List<AuthenticationMachtigingsDienst>
        get() = authenticationMachtingsDiensten
        set(value) {
            authenticationMachtingsDiensten = value.toMutableList()
        }

    private var machtigingsDienstenUnavailable = false

    init {
        try {
            // first load the new machtigingsdienst configurations from the configurations properties
            this.authenticationMachtingsDiensten.addAll(authenticationMachtingsDienstConfig.getMachtigingsDienstListFromConfiguration())

            // second load the machtigingsdienst from a resource url, to make it backwards compatible
            if (authenticationMachtingsDienstConfig.resourceUrl != null) {
                val json = resourceLoader.getResource(authenticationMachtingsDienstConfig.resourceUrl!!).getContentAsString(Charsets.UTF_8)
                logger.debug { "Machtigingsdiensten is loaded: $json" }
                this.authenticationMachtingsDiensten.addAll(Mapper.get().readValue(json, object : TypeReference<List<AuthenticationMachtigingsDienst>>() {}))
            }
        } catch (ex: Exception) {
            machtigingsDienstenUnavailable = true
            logger.warn { "Could not load json from ${authenticationMachtingsDienstConfig.resourceUrl} with reason ${ex.message}" }
        }
    }

    @Deprecated("Will be removed in the 5.0.0 release", ReplaceWith("getAuthenticationMachtingsDienst(uuid = uuid)"))
    fun getAuthenticationMachtingDienst(uuid: UUID?): AuthenticationMachtigingsDienst? = getAuthenticationMachtingsDienst(uuid = uuid)

    fun getAuthenticationMachtingsDienst(uuid: UUID?): AuthenticationMachtigingsDienst? {
        if (uuid == null) return null
        return authenticationMachtingsDiensten.find { it.uuid == uuid }
    }

    @Deprecated(
        "Will be removed in the 5.0.0 release",
        ReplaceWith("hasMachtingsDienst(authentication = authentication)"),
    )
    fun hasMachtingDienst(authentication: CommonGroundAuthentication): Boolean = hasMachtingsDienst(authentication = authentication)

    fun hasMachtingsDienst(authentication: CommonGroundAuthentication): Boolean = authentication.machtigingsDienstUUIDs(authenticationMachtingsDienstConfig.allMachtigingUuid) != null

    /**
     * Zaaktypes a mandated business user may access: null when unrestricted, empty when denied.
     */
    fun zaakTypes(authentication: CommonGroundAuthentication): List<UUID>? = allowedTypes(authentication) { it.zaakTypes }

    /**
     * Taaktypes a mandated business user may access: null when unrestricted, empty when denied.
     */
    fun taakTypes(authentication: CommonGroundAuthentication): List<String>? = allowedTypes(authentication) { it.taakTypes }

    /**
     * Producttypes a mandated business user may access: null when unrestricted, empty when denied.
     */
    fun productTypes(authentication: CommonGroundAuthentication): List<UUID>? = allowedTypes(authentication) { it.productTypes }

    fun isAllowedZaakType(
        authentication: CommonGroundAuthentication,
        zaakTypeUUID: UUID,
    ): Boolean {
        val zaaktypes = zaakTypes(authentication) ?: return true
        return zaaktypes.contains(zaakTypeUUID)
    }

    fun isAllowedZaakTypes(
        authentication: CommonGroundAuthentication,
        zaakTypeUUIDs: List<UUID>,
    ): Boolean {
        val zaaktypes = zaakTypes(authentication) ?: return true
        return zaakTypeUUIDs.any { it in zaaktypes }
    }

    /**
     * The given zaaktypes limited to those the mandate allows; unchanged when the user is unrestricted.
     */
    fun filterAllowedZaakTypes(
        authentication: CommonGroundAuthentication,
        zaakTypeUUIDs: List<UUID>,
    ): List<UUID> {
        val zaaktypes = zaakTypes(authentication) ?: return zaakTypeUUIDs
        return zaakTypeUUIDs.filter { it in zaaktypes }
    }

    fun isAllowedTaakType(
        authentication: CommonGroundAuthentication,
        taakType: String,
    ): Boolean {
        val taaktypes = taakTypes(authentication) ?: return true
        return taaktypes.contains(taakType)
    }

    fun isAllowedProductType(
        authentication: CommonGroundAuthentication,
        productTypeUUID: UUID,
    ): Boolean {
        val productTypes = productTypes(authentication) ?: return true
        return productTypes.contains(productTypeUUID)
    }

    fun isAllowedProductTypes(
        authentication: CommonGroundAuthentication,
        productTypeUUIDs: List<UUID>? = emptyList(),
    ): Boolean =
        filterAllowedProductTypes(
            authentication = authentication,
            productTypeUUIDs = productTypeUUIDs,
        ).isNotEmpty()

    fun filterAllowedProductTypes(
        authentication: CommonGroundAuthentication,
        productTypeUUIDs: List<UUID>?,
    ): List<UUID> {
        val productTypes = productTypes(authentication) ?: return productTypeUUIDs ?: emptyList()
        if (productTypeUUIDs.isNullOrEmpty()) {
            return productTypes
        }

        return productTypeUUIDs.filter { it in productTypes }
    }

    /**
     * Types of one kind a mandated business user may access: null when unrestricted, empty when denied.
     *
     * Denied when the machtigingsdiensten could not be loaded, or when machtigingsdiensten are configured, no
     * configured dienst matches the mandate and [AuthenticationMachtigingsDienstConfig.allowUnknownDiensten] is off.
     * Matched diensten without types of this kind leave it unrestricted.
     */
    private fun <T> allowedTypes(
        authentication: CommonGroundAuthentication,
        types: (AuthenticationMachtigingsDienst) -> List<T>,
    ): List<T>? {
        if (authentication !is BedrijfAuthentication) {
            return null
        }
        val uuids = authentication.machtigingsDienstUUIDs(authenticationMachtingsDienstConfig.allMachtigingUuid) ?: return null
        if (machtigingsDienstenUnavailable) {
            logger.warn { "Denied mandate $uuids: machtigingsdiensten could not be loaded" }
            return emptyList()
        }
        val diensten = uuids.mapNotNull { getAuthenticationMachtingsDienst(it) }
        if (diensten.isEmpty() && machtigingsDienstenConfigured()) {
            if (authenticationMachtingsDienstConfig.allowUnknownDiensten) {
                return null
            }
            logger.warn { "Denied mandate $uuids: no configured machtigingsdienst matches" }
            return emptyList()
        }
        return diensten.flatMap(types).ifEmpty { null }
    }

    private fun machtigingsDienstenConfigured(): Boolean = authenticationMachtingsDienstConfig.resourceUrl != null || authenticationMachtingsDienstConfig.configurations.isNotEmpty()

    companion object {
        private val logger: KLogger = KotlinLogging.logger {}
    }
}