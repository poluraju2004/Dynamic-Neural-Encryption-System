#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v mvn >/dev/null 2>&1; then
  echo "Apache Maven 3.9+ is required. Install Maven and retry."
  exit 1
fi
mvn clean package
java -jar target/DyNES-Java-3.0.0.jar
