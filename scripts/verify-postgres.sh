#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export POSTGRES_PASSWORD="$(openssl rand -hex 24)"
container="itda-auth-verify-$(date +%s)-$$"
redis_container="${container}-redis"
cleanup() { docker rm -f "$container" "$redis_container" >/dev/null 2>&1 || true; }
trap cleanup EXIT
# This creates an isolated database and never connects to the running application DB.
docker run --detach --rm --name "$container" \
  --publish 127.0.0.1::5432 \
  --env POSTGRES_DB=itda_test --env POSTGRES_USER=itda_test --env POSTGRES_PASSWORD \
  postgres:16-alpine >/dev/null
docker run --detach --rm --name "$redis_container" --publish 127.0.0.1::6379 redis:8-alpine >/dev/null
export REDIS_HOST=127.0.0.1
export REDIS_PORT="$(docker port "$redis_container" 6379/tcp | sed 's/.*://')"
ready=false
for attempt in {1..30}; do
  if docker exec "$container" pg_isready -U itda_test -d itda_test >/dev/null 2>&1; then
    ready=true
    break
  fi
  sleep 1
done
if [ "$ready" != true ]; then
  echo "Temporary PostgreSQL did not become ready." >&2
  exit 1
fi
port="$(docker port "$container" 5432/tcp | sed 's/.*://')"
export ITDA_TEST_DB_URL="jdbc:postgresql://127.0.0.1:${port}/itda_test"
export ITDA_TEST_DB_DRIVER=org.postgresql.Driver
export ITDA_TEST_DB_USER=itda_test
export ITDA_TEST_DB_PASSWORD="$POSTGRES_PASSWORD"
export ITDA_TEST_DDL=validate
export ITDA_TEST_FLYWAY=true
./gradlew test --rerun-tasks
# Print only migration versions and state, never credentials or tokens.
docker exec "$container" psql -U itda_test -d itda_test -c \
  'SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;'
