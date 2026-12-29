#!/usr/bin/env bash
set -euo pipefail

# Postgres seeds (example query; check if table created)
docker compose exec -T postgres psql -U "${POSTGRES_USER}" -d "${USER_DB}" -c "SELECT count(*) FROM users;" || true

# Mongo count
echo "Mongo events count:"
docker compose exec -T mongo mongosh --quiet --eval 'db.getSiblingDB("'${MONGO_DB:-northstars}'").events.count()'
