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
package nl.nlportal.berichten.domain

import java.time.LocalDateTime
import java.util.UUID
import nl.nlportal.vtbapi.client.domain.berichten.VTBApiBericht
import nl.nlportal.vtbapi.client.domain.berichten.VTBApiBijlage
import nl.nlportal.vtbapi.client.domain.berichten.VTBApiIsGerelateerdAan

data class VTBBericht(
    val uuid: UUID,
    val url: String,
    val urn: String,
    val onderwerp: String,
    val berichtTekst: String,
    val publicatiedatum: LocalDateTime? = null,
    val referentie: String? = null,
    val ontvanger: String,
    val geopendOp: LocalDateTime? = null,
    var geopend: Boolean? = false,
    val berichtType: String,
    val isGerelateerdAan: List<VTBIsGerelateerdAan>? = emptyList(),
    val einddatumHandelingsTermijn: LocalDateTime? = null,
    val bijlagen: List<VTBBijlage> = emptyList(),
) {
    companion object {
        fun fromApi(
            vtbApiBericht: VTBApiBericht,
        ): VTBBericht =
            VTBBericht(
                uuid = vtbApiBericht.uuid,
                url = vtbApiBericht.url,
                urn = vtbApiBericht.urn,
                onderwerp = vtbApiBericht.onderwerp,
                berichtTekst = vtbApiBericht.berichtTekst,
                publicatiedatum = vtbApiBericht.publicatiedatum,
                referentie = vtbApiBericht.referentie,
                geopendOp = vtbApiBericht.geopendOp,
                geopend = vtbApiBericht.geopendOp != null,
                ontvanger = vtbApiBericht.ontvanger,
                berichtType = vtbApiBericht.berichtType,
                isGerelateerdAan = vtbApiBericht.isGerelateerdAan?.map { VTBIsGerelateerdAan.fromApi(it) },
                einddatumHandelingsTermijn = vtbApiBericht.einddatumHandelingsTermijn,
                bijlagen = vtbApiBericht.bijlagen.map { VTBBijlage.fromApi(it) },
            )
    }
}

data class VTBIsGerelateerdAan(
    val urn: String,
) {
    companion object {
        fun fromApi(
            isGerelateerdAanApi: VTBApiIsGerelateerdAan,
        ): VTBIsGerelateerdAan =
            VTBIsGerelateerdAan(
                urn = isGerelateerdAanApi.urn,
            )
    }
}

data class VTBBijlage(
    val informatieObject: String,
    val omschrijving: String? = null,
) {
    companion object {
        fun fromApi(
            bijlagenApi: VTBApiBijlage,
        ): VTBBijlage =
            VTBBijlage(
                informatieObject = bijlagenApi.informatieObject,
                omschrijving = bijlagenApi.informatieObject,
            )

        fun toApi(
            bijlagen: VTBBijlage,
        ): VTBApiBijlage =
            VTBApiBijlage(
                informatieObject = bijlagen.informatieObject,
                omschrijving = bijlagen.informatieObject,
            )
    }
}