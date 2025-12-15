#!/usr/bin/env bash
set -e

rm -f ./data/docs/test/.ingest.lock

docker compose down -v
docker compose up -d --build

echo "⏳ Waiting 10s for infra..."
sleep 10

./gradlew bootRun
