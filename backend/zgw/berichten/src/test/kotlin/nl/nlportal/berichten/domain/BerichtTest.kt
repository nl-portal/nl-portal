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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class BerichtTest {
    @Test
    @Suppress("DEPRECATION")
    fun `should construct with 4_0_0 arguments and expose id as uuid`() {
        val id = UUID.randomUUID()

        val bericht =
            Bericht(
                id = id,
                berichtTekst = "tekst",
                berichtType = BerichtType.NOTIFICATIE,
                bijlages = emptyList(),
                einddatumHandelingstermijn = LocalDateTime.now(),
                geopend = false,
                handelingsperspectief = BerichtHandelingsperspectief.INFORMATIE_ONTVANGEN,
                identificatie = BerichtIdentificatie(type = "bsn", value = "999993847"),
                onderwerp = "onderwerp",
                publicatiedatum = LocalDateTime.now(),
                referentie = null,
            )

        assertEquals(id, bericht.uuid)
        assertEquals(bericht.id, bericht.uuid)
    }

    @Test
    fun `should fail uuid without id`() {
        val bericht =
            Bericht(
                berichtTekst = "tekst",
                berichtType = BerichtType.NOTIFICATIE,
                bijlages = emptyList(),
                einddatumHandelingstermijn = LocalDateTime.now(),
                geopend = false,
                handelingsperspectief = BerichtHandelingsperspectief.INFORMATIE_ONTVANGEN,
                identificatie = BerichtIdentificatie(type = "bsn", value = "999993847"),
                onderwerp = "onderwerp",
                publicatiedatum = LocalDateTime.now(),
            )

        assertThrows<IllegalArgumentException> { bericht.uuid }
    }
}