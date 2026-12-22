#!/bin/sh
set -eu

java -cp socketprogramminglab/out socketprogramminglab.Server &
SOCKET_PID=$!
WEB_PID=

stop_services() {
    if [ -n "$WEB_PID" ]; then
        kill "$WEB_PID" 2>/dev/null || true
    fi
    kill "$SOCKET_PID" 2>/dev/null || true
    wait "$SOCKET_PID" 2>/dev/null || true
}
trap stop_services EXIT INT TERM

mkdir -p "$(dirname "$SMARTHIRE_SQLITE_PATH")" "$DJANGO_MEDIA_ROOT" staticfiles
python manage.py migrate --noinput
python manage.py collectstatic --noinput
gunicorn smarthire_project.wsgi:application --bind "0.0.0.0:${PORT:-8000}" &
WEB_PID=$!
wait "$WEB_PID"
