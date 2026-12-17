#!/bin/sh
set -eu

# Cloud container hosts commonly provide their listening port as PORT.
if [ -n "${PORT:-}" ]; then
  case "$PORT" in
    *[!0-9]*|'') echo "PORT must contain digits only" >&2; exit 1 ;;
  esac
  sed -i "s/port=\"8080\"/port=\"$PORT\"/" "$CATALINA_HOME/conf/server.xml"
fi

exec "$CATALINA_HOME/bin/catalina.sh" run
