#!/bin/bash
# An operator volume written for an older release must still start the candidate. The volume survives an image
# replacement, so the check starts the candidate with a volume that holds what such a volume holds: a known override,
# a key no file knows, a key of a feature the candidate no longer has, and PacketFinal = True. A second start with
# PacketFinal = False records what the candidate does with it.
#
# Usage: old-operator-config.sh ARCH HEAD_SHA
# Environment: L2JFREE_IMAGE (default l2jfree:ci), PACKET_FINAL_FALSE (stops|starts; default starts, "stops" from the
# step that removes the old protocol)
# Writes old-operator-config/ with the logs and the verdicts, and the SHA of the run.
set -euo pipefail

arch="${1:?architecture}"
head_sha="${2:?head sha}"
image="${L2JFREE_IMAGE:-l2jfree:ci}"
expect_false="${PACKET_FINAL_FALSE:-starts}"
project="oldoperator"
out="old-operator-config"
compose=(docker compose -p "$project" -f deploy/compose.yaml -f "$out/override.compose.yaml")
keys=engine/java/game/src/test/resources/config-keys/v3.3.3.txt

mkdir -p "$out"
export L2JFREE_IMAGE="$image"

# A key of a feature that the candidate may have removed: the first key of the elayne and the telnet files of v3.3.3.
old_elayne="$(awk '$1 == "elayne.properties" { print $2; exit }' "$keys")"
old_telnet="$(awk '$1 == "telnet.properties" { print $2; exit }' "$keys")"
test -n "$old_elayne" && test -n "$old_telnet"

docker volume create "${project}_config" >/dev/null
cat > "$out/override.compose.yaml" <<YAML
services:
  server:
    volumes:
      - config:/var/lib/l2jfree/config
volumes:
  config:
    external: true
    name: ${project}_config
YAML

write_config() {
	local packet_final="$1"
	docker run --rm --entrypoint bash -v "${project}_config:/var/lib/l2jfree/config" "$image" -c "
		cd /var/lib/l2jfree/config
		printf '%s\n' 'PacketFinal = $packet_final' 'OperatorProbeUnknownKey = 1' > server.properties
		printf '%s\n' 'GeoData = 1' > geodata.properties
		printf '%s\n' '$old_elayne = True' > elayne.properties
		printf '%s\n' '$old_telnet = True' > telnet.properties"
}

cleanup() { "${compose[@]}" down -v >/dev/null 2>&1 || true; docker volume rm "${project}_config" >/dev/null 2>&1 || true; }
trap cleanup EXIT

fail() { echo "::error::$*"; exit 1; }

# 1. PacketFinal = True with the rest.
write_config True
"${compose[@]}" up -d --wait --wait-timeout 600 || { "${compose[@]}" logs --no-color --tail 200 server || true; fail "the candidate did not start with the old operator volume"; }
"${compose[@]}" logs --no-color server > "$out/server-true.log"

grep -q "Geo Engine: - Loading Geodata" "$out/server-true.log" || fail "the known override GeoData = 1 was not applied"
grep -q "operator file 'server.properties' sets 'OperatorProbeUnknownKey'" "$out/server-true.log" \
	|| fail "the unknown key was not named in a warning"
grep -E '(^|\| )ERROR |Exception in thread' "$out/server-true.log" && fail "the log has an ERROR line or an uncaught exception"
elayne_read="$(grep -c "no longer read" "$out/server-true.log" || true)"
echo "lines 'no longer read': $elayne_read"
"${compose[@]}" down >/dev/null 2>&1 || true

# 2. PacketFinal = False.
write_config False
set +e
"${compose[@]}" up -d --wait --wait-timeout 600
false_code=$?
set -e
"${compose[@]}" logs --no-color server > "$out/server-false.log" || true
if [ "$expect_false" = stops ]; then
	test "$false_code" -ne 0 || fail "the candidate started with PacketFinal = False"
	grep -q "only Gracia Final protocol 83 is supported; remove PacketFinal" "$out/server-false.log" \
		|| fail "the stop did not say why"
	false_verdict=stopped
else
	test "$false_code" -eq 0 || fail "the candidate did not start with PacketFinal = False before the step that removes it"
	false_verdict=started
fi

{
	echo "headSha=$head_sha"
	echo "arch=$arch"
	echo "unknownKey=OperatorProbeUnknownKey"
	echo "removedFeatureKeys=$old_elayne $old_telnet"
	echo "noLongerReadLines=$elayne_read"
	echo "packetFinalTrue=started"
	echo "packetFinalFalse=$false_verdict"
} > "$out/result.txt"
cat "$out/result.txt"
