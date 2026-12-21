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
import { GetBerichtenDocument } from "@nl-portal/nl-portal-api";

export const getBerichten = {
  request: {
    query: GetBerichtenDocument,
    variables: { pageSize: 10 },
  },
  result: {
    data: {
      getBerichten: {
        content: [
          {
            id: "9e021130-8cbd-4c6f-846a-677448e21ce8",
            uuid: "9e021130-8cbd-4c6f-846a-677448e21ce8",
            einddatumHandelingstermijn: "2024-08-18T00:00:00Z",
            publicatiedatum: "2024-07-18T00:00:00Z",
            geopend: false,
            onderwerp: "Uw aanvraag is ontvangen",
            __typename: "Bericht",
          },
        ],
        totalElements: 1,
        totalPages: 1,
        __typename: "BerichtenPage",
      },
    },
  },
};
