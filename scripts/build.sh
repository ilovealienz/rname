#!/usr/bin/env bash
# Build on a clean Linux machine, including a GitHub-hosted runner.
set -euo pipefail
cd "$(dirname "$0")/.."

# The core JAR is a provided dependency. Never commit it or bundle it in the plugin.
version=2.22.0
jar="EssentialsX-$version.jar"
sha256=bda4685105977fca2e209820a9f0ad24275bd103390a03236f38e59bfdac58e6
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

curl --fail --silent --show-error --location --retry 3 --max-time 120 \
  "https://github.com/EssentialsX/Essentials/releases/download/$version/$jar" \
  --output "$tmp/$jar"
printf '%s  %s\n' "$sha256" "$tmp/$jar" | sha256sum --check -

mvn -B -ntp org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file \
  -Dfile="$tmp/$jar" -DgroupId=net.essentialsx -DartifactId=EssentialsX \
  -Dversion="$version" -Dpackaging=jar
mvn -B -ntp clean verify
python3 full_gradient_test.py
python3 integration_smoke_test.py
python3 compare_original_gradient.py
