/*
 * Copyright 2015-2025 Den Haag, Ritense, the Netherlands.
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
package nl.nlportal.openproduct.client.domain

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonSubTypes.Type
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonValue
import java.util.UUID
import tools.jackson.databind.node.ObjectNode

data class OpenProductActie(
    val uuid: UUID,
    val naam: String,
    val url: String,
    @JsonProperty("producttype_uuid")
    val productTypeUuid: UUID? = null,
    val type: OpenProductActieType? = OpenProductActieType.DMN,
    val method: OpenProductActieApiMethodType? = OpenProductActieApiMethodType.BLANK,
    @JsonTypeInfo(include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "type", use = JsonTypeInfo.Id.NAME)
    @JsonSubTypes(
        Type(OpenProductActieDmnMapping::class, name = "dmn"),
        Type(OpenProductActieFormMapping::class, name = "formulier"),
        Type(OpenProductActieApiMapping::class, name = "api"),
    )
    val mapping: OpenProductActieMapping? = OpenProductActieDmnMapping(),
)

data class OpenProductActieDmnMappingVariable(
    val name: String,
    val classType: OpenProductDmnVariableType,
    val regex: String?,
    val value: String?,
)

data class OpenProductDmnResponse(
    val value: String,
    val type: String,
)

data class OpenProductDmnRequest(
    val key: String,
    val mapping: OpenProductDmnRequestMapping,
)

data class OpenProductDmnRequestMapping(
    val variables: Map<String, OpenProductDmnVariable>,
)

data class OpenProductDmnVariable(
    val value: Any,
    val type: OpenProductDmnVariableType,
)

data class OpenProductActieFormApiVariable(
    val product: Map<String, String>,
)

enum class OpenProductDmnVariableType(
    @JsonValue val value: String,
) {
    STRING("String"),
    INTEGER("Integer"),
    DOUBLE("Double"),
    BOOLEAN("Boolean"),
    DATE("Date"),
    LONG("Long"),
}

data class OpenProductPrefillResponse(
    val objectId: UUID,
    val hash: String,
    val formulierUrl: String,
)

data class OpenProductPrefillObject(
    val nonce: String,
    val identificatie: OpenProductPrefillObjectIdentificatie,
    val data: ObjectNode,
)

data class OpenProductPrefillObjectIdentificatie(
    val type: OpenProductPrefillObjectIdentificatieType,
    val value: String,
)

enum class OpenProductPrefillObjectIdentificatieType(
    @JsonValue val value: String,
) {
    KVK("kvk"),
    BSN("bsn"),
}

enum class OpenProductActieType(
    @JsonValue val value: String,
) {
    DMN("dmn"),
    FORMULIER("formulier"),
    API("api"),
    ;

    override fun toString() = this.value
}

enum class OpenProductActieApiMethodType(
    @JsonValue val method: String,
) {
    GET("get"),
    POST("post"),
    BLANK(""),
    ;

    override fun toString() = this.method
}

interface OpenProductActieMapping

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
data class OpenProductActieDmnMapping(
    val static: List<OpenProductActieDmnMappingVariable>? = null,
    val product: List<OpenProductActieDmnMappingVariable>? = emptyList(),
) : OpenProductActieMapping

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
data class OpenProductActieFormMapping(
    val variabelen: OpenProductActieFormApiVariable? = null,
) : OpenProductActieMapping

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
data class OpenProductActieApiMapping(
    val variabelen: OpenProductActieFormApiVariable? = null,
) : OpenProductActieMapping

enum class OpenProductActiesFilters(
    @JsonValue val value: String,
) : OpenProductFilters {
    PAGE("page"),
    PAGE_SIZE("page_size"),
    NAAM("naam"),
    NAAM_CONTAINS("naam__contains"),
    DMN_CONFIG_NAAM("dmn_config__naam"),
    DMN_CONFIG_TABEL_ENDPOINT("dmn_config__tabel_endpoint"),
    DMN_TABEL_ID("dmn_tabel_id"),
    PRODUCTTYPE_CODE("producttype__code"),
    PRODUCTTYPE_NAAM("producttype__naam"),
    PRODUCTTYPE_UUID("producttype__uuid"),
    UNIFORM_PRODUCT_NAAM("uniforme_product_naam"),
    TYPE("type"),
    ;

    override fun toString() = this.value
}