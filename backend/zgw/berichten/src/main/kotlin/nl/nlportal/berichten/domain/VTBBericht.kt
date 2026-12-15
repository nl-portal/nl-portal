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
        ): VTBBericht = VTBBericht(
            uuid = vtbApiBericht.uuid,
            url = vtbApiBericht.url,
            urn = vtbApiBericht.urn,
            onderwerp = vtbApiBericht.onderwerp,
            berichtTekst = vtbApiBericht.berichtTekst,
            publicatiedatum = vtbApiBericht.publicatiedatum,
            referentie = vtbApiBericht.referentie,
            geopendOp = vtbApiBericht.geopendOp,
            geopend = vtbApiBericht.geopend,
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
        ): VTBIsGerelateerdAan = VTBIsGerelateerdAan(
                urn = isGerelateerdAanApi.urn
            )
    }
}

data class VTBBijlage(
    val informatieObject: String,
    val omschrijving: String? = null,
) {
    companion object {
        fun fromApi(
            bijlagenApi: VTBApiBijlage
        ): VTBBijlage = VTBBijlage(
            informatieObject = bijlagenApi.informatieObject,
            omschrijving = bijlagenApi.informatieObject
        )

        fun toApi(
            bijlagen: VTBBijlage
        ): VTBApiBijlage = VTBApiBijlage(
            informatieObject = bijlagen.informatieObject,
            omschrijving = bijlagen.informatieObject
        )
    }
}
