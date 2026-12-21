#!/bin/bash
# The migration of the world schema that drops the tables of the removed features, rehearsed on the volumes of an
# operator: the stack runs the image of the release 3.3.3 (by digest), a smoke account makes a character, psql fills every
# table that the new migration drops, and the stack is replaced by the image of this commit on the same volumes.
#
# Usage: migration-rehearsal.sh ARCH HEAD_SHA
# Environment: L2JFREE_IMAGE (default l2jfree:ci), SMOKE_JAR (default dist/l2jfree-smoke.jar)
# Writes migration-rehearsal/ with the SHA of the run, the schema versions and the tables before and after, and the row
# counts of the tables that stay.
set -euo pipefail

arch="${1:?architecture}"
head_sha="${2:?head sha}"
new="${L2JFREE_IMAGE:-l2jfree:ci}"
smoke="${SMOKE_JAR:-dist/l2jfree-smoke.jar}"
# The index of the release 3.3.3; the compose bundle of that release pins the same digest.
old="ghcr.io/l2go/l2jfree:3.3.3@sha256:7eacc901ae4d2384b41115caca1b12bf266900db5cfa26c883cebb1319f5ce55"
out="migration-rehearsal"
dropped=(forum_post forum_topic forum player_mail changelog_entry couple lottery_round ctf_event_team ctf_event
	tvt_event_team tvt_event dm_event vip_event_route)
compose=(docker compose -f deploy/compose.yaml)

mkdir -p "$out"
echo "$head_sha" > "$out/head-sha.txt"
echo "$arch" > "$out/arch.txt"

sql() { "${compose[@]}" exec -T db psql -U postgres -d l2jfree -v ON_ERROR_STOP=1 -Atq "$@"; }
tables() { sql -c "SELECT table_name FROM information_schema.tables WHERE table_schema = 'world' AND table_type = 'BASE TABLE' ORDER BY 1"; }
counts() {
	sql -c "SELECT table_name || ' ' || (xpath('/row/c/text()', query_to_xml(format('SELECT count(*) AS c FROM world.%I', table_name), false, true, '')))[1]::text FROM information_schema.tables WHERE table_schema = 'world' AND table_type = 'BASE TABLE' ORDER BY 1"
}
versions() { sql -c "SELECT version || ' ' || success FROM world.flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank"; }

cleanup() { L2JFREE_IMAGE="$new" "${compose[@]}" down -v >/dev/null 2>&1 || true; }
trap cleanup EXIT

docker pull "$old"
L2JFREE_IMAGE="$new" "${compose[@]}" down -v
L2JFREE_IMAGE="$old" "${compose[@]}" up -d --wait --wait-timeout 600
password="$(openssl rand -hex 8)"
echo "::add-mask::$password"
java -jar "$smoke" --host 127.0.0.1 --timeout-seconds 240 --account smokemigrate --password "$password" --existing-characters 0

# every table that the migration drops, with a row in it
sql <<'SQL'
INSERT INTO world.couple (id, player1_id, player2_id, engaged_at)
	SELECT 1951900001, id, id, now() FROM world.player LIMIT 1;
INSERT INTO world.forum (id, name, parent_forum_id, kind, access, owner_player_id, owner_clan_id)
	VALUES (1951900001, 'MigrationRehearsal', NULL, 0, 0, NULL, NULL);
INSERT INTO world.forum_topic (forum_id, topic_number, name, created_at, author_name, author_player_id, kind)
	VALUES (1951900001, 1, 'topic', now(), 'author', NULL, 0);
INSERT INTO world.forum_post (forum_id, topic_number, post_number, author_name, author_player_id, posted_at, body)
	VALUES (1951900001, 1, 0, 'author', NULL, now(), 'post');
INSERT INTO world.player_mail (player_id, sender_player_id, folder, recipient_names, subject, message, sent_at, delete_at)
	SELECT id, NULL, 'inbox', 'name', 'subject', 'message', now(), now() + interval '1 day' FROM world.player LIMIT 1;
INSERT INTO world.changelog_entry (published_on, introduction, body, author) VALUES (current_date, 'intro', 'body', 'author');
INSERT INTO world.lottery_round (id, end_at) VALUES (1951900001, now());
INSERT INTO world.ctf_event DEFAULT VALUES;
INSERT INTO world.ctf_event_team (team_number, name, x, y, z, flag_x, flag_y, flag_z) VALUES (0, 'team', 1, 2, 3, 4, 5, 6);
INSERT INTO world.tvt_event DEFAULT VALUES;
INSERT INTO world.tvt_event_team (team_number, name, x, y, z) VALUES (0, 'team', 1, 2, 3);
INSERT INTO world.dm_event DEFAULT VALUES;
INSERT INTO world.vip_event_route (race_id, end_x, end_y, end_z, start_x, start_y, start_z)
	SELECT min(id), 1, 2, 3, 4, 5, 6 FROM world.race ON CONFLICT (race_id) DO NOTHING;
SQL
for t in "${dropped[@]}"; do
	n="$(sql -c "SELECT count(*) FROM world.$t")"
	test "$n" -ge 1 || { echo "::error::the table $t has no row to rehearse with"; exit 1; }
done

tables > "$out/tables-before.txt"
counts > "$out/counts-before.txt"
versions > "$out/versions-before.txt"
if grep -q '^1.11 ' "$out/versions-before.txt"; then echo "::error::the old image already has the migration 1.11"; exit 1; fi

L2JFREE_IMAGE="$new" "${compose[@]}" up -d --wait --wait-timeout 600
test "$(docker inspect -f '{{.Config.Image}}' l2jfree-server-1)" = "$new"

tables > "$out/tables-after.txt"
counts > "$out/counts-after.txt"
versions > "$out/versions-after.txt"

grep -qx '1.11 true' "$out/versions-after.txt" || { echo "::error::the schema world is not at version 1.11 with success"; cat "$out/versions-after.txt"; exit 1; }
for t in "${dropped[@]}"; do
	if grep -qx "$t" "$out/tables-after.txt"; then echo "::error::the table $t is still there"; exit 1; fi
done
# the other tables are the same ones
expected="$(grep -vxF "$(printf '%s\n' "${dropped[@]}")" "$out/tables-before.txt" || true)"
test "$expected" = "$(cat "$out/tables-after.txt")" || { echo "::error::the tables that stay are not the same"; diff <(echo "$expected") "$out/tables-after.txt" || true; exit 1; }
# a player and an account stay where they were
for t in player; do
	b="$(grep "^$t " "$out/counts-before.txt")"; a="$(grep "^$t " "$out/counts-after.txt")"
	test "$a" = "$b" || { echo "::error::rows of $t: before '$b', after '$a'"; exit 1; }
done

python3 deploy/probe/login_init.py --host 127.0.0.1 --port 2106 --timeout 60
java -jar "$smoke" --host 127.0.0.1 --timeout-seconds 240 --account smokemigrate --password "$password" --existing-characters 1
echo passed > "$out/result.txt"
