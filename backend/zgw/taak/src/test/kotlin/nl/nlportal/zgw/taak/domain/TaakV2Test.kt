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
package nl.nlportal.zgw.taak.domain

import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TaakV2Test {
    @Test
    @Suppress("DEPRECATION")
    fun `should construct with 4_0_0 arguments and expose id as uuid`() {
        val id = UUID.randomUUID()

        val taak =
            TaakV2(
                id = id,
                titel = "titel",
                status = TaakStatus.OPEN,
                soort = TaakSoort.URL,
                verloopdatum = null,
                identificatie = TaakIdentificatie(type = "bsn", value = "569312863"),
                koppeling = TaakKoppeling(registratie = "zaak"),
                url = null,
                portaalformulier = null,
                ogonebetaling = null,
                eigenaar = "gzac",
            )

        assertEquals(id, taak.uuid)
        assertEquals(taak.id, taak.uuid)
    }
}