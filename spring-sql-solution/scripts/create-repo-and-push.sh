#!/usr/bin/env bash
set -euo pipefail
if [ $# -lt 2 ]; then
  echo "Usage: $0 <github-username> <repo-name>"
  exit 1
fi
USER="$1"
REPO="$2"
mvn -DskipTests clean package
mkdir -p release
cp target/spring-sql-solution-1.0.0.jar release/
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin "https://github.com/${USER}/${REPO}.git"
git push -u origin main
echo "Pushed. Raw JAR URL will be:"
echo "https://raw.githubusercontent.com/${USER}/${REPO}/main/release/spring-sql-solution-1.0.0.jar"
