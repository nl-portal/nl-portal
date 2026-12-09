declare global {
  interface Window {
    OIDC_AUTHORITY_URL?: string;
    /** @deprecated Use OIDC_AUTHORITY_URL. */
    OIDC_URL?: string;
    /** @deprecated Use OIDC_AUTHORITY_URL. */
    OIDC_REALM?: string;
    OIDC_CLIENT_ID: string;
    OIDC_REDIRECT_URI: string;
    OIDC_POST_LOGOUT_REDIRECT_URI?: string;
    OIDC_AUTO_IDLE_SESSION_LOGOUT?: string;
    OIDC_IDLE_TIMEOUT_MINUTES?: string;
    OIDC_MAX_RETRIES?: string;
    OIDC_RETRY_DELAY_SECONDS?: string;
    GRAPHQL_URI: string;
    REST_URI: string;
  }
}

export {};
