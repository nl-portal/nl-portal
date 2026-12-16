/*
 * Copyright 2015-2024 Den Haag, Ritense, the Netherlands.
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
package nl.nlportal.berichten.domain

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonInclude.Include
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import java.time.LocalDateTime

@JsonInclude(Include.NON_NULL)
data class BerichtObject(
    val berichtTekst: String,
    var berichtType: BerichtType,
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    val bijlages: List<String> = emptyList(),
    val einddatumHandelingstermijn: LocalDateTime,
    var geopend: Boolean,
    val handelingsperspectief: BerichtHandelingsperspectief,
    val identificatie: BerichtIdentificatie,
    val onderwerp: String,
    val publicatiedatum: LocalDateTime,
    val referentie: String? = null,
)