#!/usr/bin/env bash

set -u

port="${PORT:-8080}"

exec timeout 3 bash -c '
  exec 3<>/dev/tcp/127.0.0.1/${1} || exit 1
  printf "GET /api/v1/health HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n" >&3
  IFS= read -r -t 3 status_line <&3 || exit 1
  case "$status_line" in
    *" 200 "*) exit 0 ;;
    *" 200"*) exit 0 ;;
  esac
  exit 1
' bash "$port"
