#!/bin/bash
# The path of the operator, run the way an operator on Docker Desktop sets it up: synthetic geodata in a volume that
# the container only reads, a geodata.properties in the operator volume that turns it on, the stack up with --wait, the
# log of the world checked for one `Max Layers` line per region and for no error of the geodata, and the smoke client
# of the build run from a Temurin container on the network of the stack.
#
# Usage: operator-path.sh ARCH HEAD_SHA
# Environment: L2JFREE_IMAGE (default l2jfree:ci), SMOKE_JAR (default dist/l2jfree-smoke.jar), REGIONS (default 3)
# Writes operator-path/ with the log excerpt, the exit codes, and the SHA of the run.
set -euo pipefail

arch="${1:?architecture}"
head_sha="${2:?head sha}"
image="${L2JFREE_IMAGE:-l2jfree:ci}"
smoke="${SMOKE_JAR:-dist/l2jfree-smoke.jar}"
regions="${REGIONS:-3}"
project="operatorpath"
out="operator-path"
compose=(docker compose -p "$project" -f deploy/compose.yaml -f "$out/override.compose.yaml")

mkdir -p "$out" "$out/geodata"
export L2JFREE_IMAGE="$image"

# The first regions of the generator: 20_18, 21_18, ...
names=()
for i in $(seq 0 $((regions - 1))); do names+=("$((20 + i))_18"); done
python3 -I tools/ci/synthetic-geodata.py "$out/geodata" "${names[@]}"

docker volume create "${project}_geodata" >/dev/null
docker volume create "${project}_config" >/dev/null
docker run --rm --user 0 --entrypoint bash -v "${project}_geodata:/to" -v "$PWD/$out/geodata/data/geodata:/from:ro" \
	"$image" -c 'cp /from/* /to/ && chmod -R a+rX /to'
docker run --rm --entrypoint bash -v "${project}_config:/var/lib/l2jfree/config" "$image" -c \
	'printf "%s\n" "GeoData = 1" > /var/lib/l2jfree/config/geodata.properties'

# The override of the guide for an operator with geodata: the data directory of the datapack, read only.
cat > "$out/override.compose.yaml" <<YAML
services:
  server:
    volumes:
      - geodata:/opt/l2jfree/data/geodata:ro
      - config:/var/lib/l2jfree/config
volumes:
  geodata:
    external: true
    name: ${project}_geodata
  config:
    external: true
    name: ${project}_config
YAML

cleanup() { "${compose[@]}" down -v >/dev/null 2>&1 || true; docker volume rm "${project}_geodata" "${project}_config" >/dev/null 2>&1 || true; }
trap cleanup EXIT

"${compose[@]}" up -d --wait --wait-timeout 600 || { "${compose[@]}" logs --no-color --tail 200 server || true; exit 1; }
"${compose[@]}" logs --no-color server > "$out/server.log"

layers="$(grep -c 'Geo Engine: - Max Layers:' "$out/server.log" || true)"
echo "Max Layers lines: $layers for $regions regions"
test "$layers" -eq "$regions" || { echo "::error::the log has $layers 'Max Layers' lines for $regions regions"; exit 1; }
if grep -E 'Failed to Load GeoFile:|Broken geofile' "$out/server.log"; then
	echo "::error::the log reports a geodata error"
	exit 1
fi

# The same client the release page carries, run the way a host without a Java installation would run it.
network="${project}_default"
set +e
docker run --rm --network "$network" -v "$PWD/$(dirname "$smoke"):/dist:ro" eclipse-temurin:25-jre \
	java -jar "/dist/$(basename "$smoke")" --host server --timeout-seconds 240 > "$out/smoke.log" 2>&1
smoke_code=$?
set -e
tail -n 5 "$out/smoke.log"

{
	echo "headSha=$head_sha"
	echo "arch=$arch"
	echo "regions=$regions"
	echo "maxLayersLines=$layers"
	echo "smokeExitCode=$smoke_code"
	grep -m1 'Geo Engine: - Loading Geodata' "$out/server.log" || true
	grep 'Geo Engine: - Max Layers:' "$out/server.log" || true
} > "$out/result.txt"
cat "$out/result.txt"
test "$smoke_code" -eq 0 || { echo "::error::the smoke client exited with $smoke_code"; exit 1; }
