#!/bin/sh
set -eu
BASE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
case "${1:-status}" in
  proxy)
    exec /usr/bin/python3 -B "$BASE/proxy.py"
    ;;
  start)
    shift
    exec /usr/bin/python3 -B "$BASE/tunnel.py" "$@"
    ;;
  status)
    lsof -nP -iTCP:18080 -iTCP:18081 -sTCP:LISTEN || true
    echo 'El túnel solo se inicia con start --autorizar-publicacion --allowed-mail CORREO.'
    echo 'Si está activo, el enlace vigente figura en su terminal; no se mantiene un registro de URLs.'
    ;;
  stop)
    exec /usr/bin/python3 -B "$BASE/stop.py"
    ;;
  *) echo 'Uso: sh control.sh {proxy|start|status|stop}' >&2; exit 2 ;;
esac
