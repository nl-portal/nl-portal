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
import { afterEach, describe, expect, it, vi } from "vitest";
import { verifyConfig } from "./verify-config";

const validConfig = {
  OIDC_CLIENT_ID: "nl-portal",
  OIDC_AUTHORITY_URL: "http://localhost:8082/auth/realms/nlportal",
  OIDC_REDIRECT_URI: "http://localhost:3000",
  GRAPHQL_URI: "http://localhost:8080/graphql",
  REST_URI: "http://localhost:8080/api",
};

describe("verifyConfig", () => {
  afterEach(() => vi.restoreAllMocks());

  it("returns true when all required values are set", () => {
    expect(verifyConfig(validConfig)).toBe(true);
  });

  it("returns false and logs every missing value", () => {
    const log = vi.spyOn(console, "log").mockImplementation(() => {});

    expect(
      verifyConfig({
        ...validConfig,
        OIDC_AUTHORITY_URL: "",
        REST_URI: undefined,
      }),
    ).toBe(false);
    expect(log).toHaveBeenCalledWith("OIDC_AUTHORITY_URL is not set");
    expect(log).toHaveBeenCalledWith("REST_URI is not set");
    expect(log).toHaveBeenCalledTimes(2);
  });

  it("accepts the deprecated OIDC_URL and OIDC_REALM instead of OIDC_AUTHORITY_URL", () => {
    expect(
      verifyConfig({
        ...validConfig,
        OIDC_AUTHORITY_URL: undefined,
        OIDC_URL: "http://localhost:8082/auth",
        OIDC_REALM: "nlportal",
      }),
    ).toBe(true);
  });

  it("requires OIDC_REALM when OIDC_URL is used", () => {
    vi.spyOn(console, "log").mockImplementation(() => {});

    expect(
      verifyConfig({
        ...validConfig,
        OIDC_AUTHORITY_URL: undefined,
        OIDC_URL: "http://localhost:8082/auth",
      }),
    ).toBe(false);
  });
});
