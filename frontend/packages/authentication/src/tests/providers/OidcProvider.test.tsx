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
import { act } from "react";
import { createRoot } from "react-dom/client";
import { describe, expect, it, vi } from "vitest";
import { OidcProvider } from "../../context/OidcContext";

const authProviderProps = vi.fn();

vi.mock("react-oidc-context", () => ({
  AuthProvider: (props: Record<string, unknown>) => {
    authProviderProps(props);
    return null;
  },
}));

(
  globalThis as { IS_REACT_ACT_ENVIRONMENT?: boolean }
).IS_REACT_ACT_ENVIRONMENT = true;

const renderProvider = (
  maxRetries?: number,
  oidcProps: Record<string, string> = {
    authorityUrl: "http://localhost:8082/auth/realms/nlportal",
  },
) => {
  const root = createRoot(document.createElement("div"));
  act(() =>
    root.render(
      <OidcProvider
        {...oidcProps}
        clientId="nl-portal"
        redirectUri="http://localhost:3000"
        maxRetries={maxRetries}
      >
        <div />
      </OidcProvider>,
    ),
  );
  act(() => root.unmount());
  return authProviderProps.mock.lastCall?.[0];
};

describe("OidcProvider", () => {
  it("is truthy", () => {
    expect(OidcProvider).toBeTruthy();
  });

  it("limits silent renew timeout retries to 3 by default", () => {
    expect(renderProvider()).toMatchObject({
      maxSilentRenewTimeoutRetries: 3,
    });
  });

  it("passes maxRetries to the oidc client", () => {
    expect(renderProvider(5)).toMatchObject({
      maxSilentRenewTimeoutRetries: 5,
    });
  });

  it("uses authorityUrl as authority", () => {
    expect(renderProvider()).toMatchObject({
      authority: "http://localhost:8082/auth/realms/nlportal",
    });
  });

  it("falls back to url and realm when authorityUrl is not set", () => {
    expect(
      renderProvider(undefined, {
        url: "http://localhost:8082/auth",
        realm: "nlportal",
      }),
    ).toMatchObject({
      authority: "http://localhost:8082/auth/realms/nlportal",
    });
  });

  it("prefers authorityUrl over url and realm", () => {
    expect(
      renderProvider(undefined, {
        authorityUrl: "https://idp.example.com/tenant",
        url: "http://localhost:8082/auth",
        realm: "nlportal",
      }),
    ).toMatchObject({ authority: "https://idp.example.com/tenant" });
  });
});
