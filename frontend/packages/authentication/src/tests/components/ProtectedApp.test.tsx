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
import { act, Component, ReactNode } from "react";
import { createRoot, Root } from "react-dom/client";
import { IntlProvider } from "react-intl";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import ProtectedApp, { ProtectedAppProps } from "../../components/ProtectedApp";
import OidcContext from "../../context/OidcContext";

class TestErrorBoundary extends Component<
  { children: ReactNode },
  { error?: Error }
> {
  state: { error?: Error } = {};
  static getDerivedStateFromError(error: Error) {
    return { error };
  }
  render() {
    return this.state.error ? "error-page" : this.props.children;
  }
}

type AuthState = { isLoading: boolean; isAuthenticated: boolean };

let authState: AuthState;
let rerender: () => void;
const signinRedirect = vi.fn();

vi.mock("react-oidc-context", () => ({
  useAuth: () => ({
    ...authState,
    signinRedirect,
    signoutRedirect: vi.fn(),
    events: { addUserLoaded: () => () => {} },
  }),
}));

(
  globalThis as { IS_REACT_ACT_ENVIRONMENT?: boolean }
).IS_REACT_ACT_ENVIRONMENT = true;

describe("ProtectedApp signin retries", () => {
  let container: HTMLDivElement;
  let root: Root;

  const render = (props: ProtectedAppProps) => {
    rerender = () =>
      root.render(
        <IntlProvider locale="nl">
          <OidcContext.Provider
            value={{
              oidcToken: "",
              setOidcToken: () => {},
              decodedToken: undefined,
            }}
          >
            <TestErrorBoundary>
              <ProtectedApp autoIdleSessionLogout={false} {...props} />
            </TestErrorBoundary>
          </OidcContext.Provider>
        </IntlProvider>,
      );
    act(() => rerender());
  };

  // Simulates react-oidc-context: a redirect sets isLoading, a failure resets it.
  const failRedirect = () => {
    act(() => {
      authState = { isLoading: true, isAuthenticated: false };
      rerender();
    });
    act(() => {
      authState = { isLoading: false, isAuthenticated: false };
      rerender();
    });
  };

  beforeEach(() => {
    vi.useFakeTimers();
    vi.spyOn(console, "error").mockImplementation(() => {});
    signinRedirect.mockReset();
    authState = { isLoading: false, isAuthenticated: false };
    container = document.createElement("div");
    root = createRoot(container);
  });

  afterEach(() => {
    act(() => root.unmount());
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it("retries a failed redirect with a delay and shows the error page after max retries", () => {
    render({ signinMaxRetries: 2, signinRetryDelaySeconds: 1 });

    act(() => vi.advanceTimersByTime(0));
    expect(signinRedirect).toHaveBeenCalledTimes(1);

    for (let retry = 1; retry <= 2; retry++) {
      failRedirect();
      act(() => vi.advanceTimersByTime(999));
      expect(signinRedirect).toHaveBeenCalledTimes(retry);
      act(() => vi.advanceTimersByTime(1));
      expect(signinRedirect).toHaveBeenCalledTimes(retry + 1);
    }

    expect(container.textContent).toBe("");

    failRedirect();
    act(() => vi.advanceTimersByTime(60_000));
    expect(signinRedirect).toHaveBeenCalledTimes(3);
    expect(container.textContent).toBe("error-page");
  });

  it("does not retry when signinMaxRetries is 0", () => {
    render({ signinMaxRetries: 0 });

    act(() => vi.advanceTimersByTime(0));
    failRedirect();
    act(() => vi.advanceTimersByTime(60_000));
    expect(signinRedirect).toHaveBeenCalledTimes(1);
    expect(container.textContent).toBe("error-page");
  });
});
