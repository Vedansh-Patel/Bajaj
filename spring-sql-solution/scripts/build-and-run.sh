#!/usr/bin/env bash
set -euo pipefail
echo "Building project (requires Maven & Java 17+)..."
mvn -DskipTests clean package
JAR="target/spring-sql-solution-1.0.0.jar"
if [ -f "$JAR" ]; then
  echo "Built: $JAR"
  echo "Run with: java -jar $JAR"
else
  echo "Build failed: jar not found"
  exit 1
fi
