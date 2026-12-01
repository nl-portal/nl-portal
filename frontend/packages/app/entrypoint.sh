#!/bin/sh
echo "[NL Portal] Substituting configuration from env vars"

envsubst < /usr/share/nginx/html/config.template.js > /tmp/config.js

echo "[NL Portal] Done replacing variables in config.js"

mkdir -p /tmp/nginx
if [ "${BACKEND_PROXY_ENABLED:-false}" = "true" ]; then
  if [ -z "${BACKEND_PROXY_URL}" ]; then
    echo "[NL Portal] BACKEND_PROXY_ENABLED=true requires BACKEND_PROXY_URL" >&2
    exit 1
  fi
  envsubst '${BACKEND_PROXY_URL}' < /etc/nginx/snippets/backend-proxy.conf > /tmp/nginx/backend-proxy.conf
  echo "[NL Portal] Backend proxy enabled: ${BACKEND_PROXY_URL}"
else
  : > /tmp/nginx/backend-proxy.conf
fi
