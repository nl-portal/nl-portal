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
const REQUIRED_CONFIG_KEYS = [
  "OIDC_CLIENT_ID",
  "OIDC_REDIRECT_URI",
  "GRAPHQL_URI",
  "REST_URI",
] as const;

type RequiredConfig = Partial<
  Record<
    | (typeof REQUIRED_CONFIG_KEYS)[number]
    | "OIDC_AUTHORITY_URL"
    | "OIDC_URL"
    | "OIDC_REALM",
    string
  >
>;

export const verifyConfig = (config: RequiredConfig) => {
  const missingKeys: string[] = REQUIRED_CONFIG_KEYS.filter(
    (key) => !config[key],
  );

  // OIDC_URL and OIDC_REALM are the deprecated fallback for OIDC_AUTHORITY_URL
  if (!config.OIDC_AUTHORITY_URL && !(config.OIDC_URL && config.OIDC_REALM)) {
    missingKeys.push("OIDC_AUTHORITY_URL");
  }

  missingKeys.forEach((key) => console.log(`${key} is not set`));

  return missingKeys.length === 0;
};
