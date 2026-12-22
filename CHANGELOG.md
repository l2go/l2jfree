# Changelog

Notable changes, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) format.

## [Unreleased]

### Changed

- A server packet is turned into bytes by the thread that sends it, and the network threads only encrypt and send. A packet now shows the state its sender saw, not the state at the moment the network thread reached it.
- The smoke client names the step in the reason of a failed session, so a run of many sessions says where they stopped.
- The think of an attackable, a siege guard, a fortress siege guard, a controllable mob and a walker NPC runs on the world thread again, as one task with its application: the think records what the NPC is asked to do and the world applies it step by step, stopping when the NPC is dead or gone, or when a step changed its intention. A think that is asked for meanwhile, of the same NPC or of another, is the next task of the world, once however often it is asked for. The thread `l2jfree-npc` and the walker's rollback of a dropped move are gone.
- The world reads time and dice through `WorldClock.current()` and `WorldRandom.current()`, and its tasks run on a `WorldScheduler` (`ThreadPoolManager` is the one that runs on the clock). `scheduleGeneral`, `scheduleEffect`, `scheduleAi`, their fixed-rate forms and `executeTask` are gone: `schedule`, `scheduleAtFixedRate` and `execute` remain. A test brings a scheduler it advances by hand, a clock that stands still and dice with a seed.

### Removed

- The reload name `custom` is gone: `custom.properties` never had a setting.
- The Elayne remote administration, the geodata editor connection, the Faenor script loader with its data, and the telnet status server, with `elayne.properties`, `telnet.properties` and the `AcceptGeoeditorConn` key. A file of an operator volume that still holds these keys is not read and does not stop the start.
- The custom gameplay: the Capture the Flag, Team versus Team, Deathmatch, VIP escort and Scavenger Hunt events with their admin commands, the wedding, the adena lottery and its ticket sellers, the champion monsters. Their settings files (`autoevent.properties`, `wedding.properties`, `lottery.properties`, `champions.properties`) and the keys that only they used are gone; a key that is still in an old file is reported as unknown.
- The community board, with its forums, mail and auction, the `.mail` and `.auction` commands, the admin "Mods" menu and `CommunityType`, `BBSDefault` and the other board keys of `options.properties`. The community board button of the client answers that the board is offline.
- The packet layout of Chronicle 2.2: `PacketFinal = False` is gone and the server speaks the Gracia Final protocol 83 only. A `server.properties` that still says `PacketFinal = True` starts with a warning that the key is no longer read; one that says `False` stops the start with "only Gracia Final protocol 83 is supported; remove PacketFinal".
- The migration `V1_11` of the world schema drops the tables of the removed features: `forum`, `forum_topic`, `forum_post`, `player_mail`, `changelog_entry`, `couple`, `lottery_round`, `ctf_event`, `ctf_event_team`, `tvt_event`, `tvt_event_team`, `dm_event` and `vip_event_route`. Their rows are not kept.

### Fixed

- The slots that a warehouse, freight, seed, crop or trade request needs are counted with a cap, so a 64-bit item count can no longer wrap the 32-bit sum and pass the capacity check. No way to reach this with the shipped data is known.
- `AugmentationBlackList` excludes every item it names in any order: an unsorted list let listed items be augmented.
- `ActivityTimeOfMobsBaylor` outside its range is replaced by its default; the loader replaced the value of Sailren instead.
- A `SiegeHourList` of morning hours only is no longer reported as empty, and the hour stays among the choices of the siege time.
- A connection that the server closes receives all of the last packet: the server ended the socket while the client's bytes were unread, and the reset dropped what had not been sent.
- The price of a mercenary ticket at `RateSiegeGuardsPrice` is computed in double: a float rounded prices above 16,777,216 even at rate 1.

### Security

- The image is built on the Debian 13 slim snapshot of 2026-12-18. The security updates are applied in a layer that the build cache keeps for as long as the base does not change, so the image of 3.3.3 still carried `login.defs` and `passwd` with CVE-2026-150246.

## [3.3.3] - 2026-12-14

### Changed

- Geodata cells are read through one cursor. A multilevel block remembers where each of its 64 cells starts, so a height, a passage, a spawn height, a step or a line of sight jumps to its cell instead of walking the cells before it. Flat and complex blocks keep their fixed stride and use the same cursor. The file stays mapped and no heights are copied onto the heap. The table costs 4 bytes for each multilevel block of an indexed region and 2 bytes for each of its cells; a region without a block index has none. The answers are those of the former walk, checked cell by cell and segment by segment against a copy of it in the tests, and a door still keys its closed passage by the layer it covers. A region is published and dropped as one object, the file with its tables, and a read takes it once, so a region loaded again while the server runs is never read with the tables of the file before it. Only a synthetic region has been measured for memory; no time has been measured yet.
- The think of an attackable, a siege guard, a fortress siege guard and a walker NPC is prepared on its own platform thread, `l2jfree-npc`, and applied on `l2jfree-world`. The thread that prepares writes no coordinate, hurts nobody and casts nothing: the moves, hits, casts and world actions (a teleport, a spawn) it asks for are held as a decision, in order, and the world thread applies the latest decision of that NPC. A decision is dropped when a newer think of the same NPC exists, when the NPC changed its intention from outside a think, when the NPC is dead or gone, and, for a step that follows or hits a target, when that target is gone or out of sight; the sight rule of 3.3.2 is not relaxed by the decision having been prepared earlier. A faction-call quest that such a think reaches is held for the world thread like the other steps. A player's think and every other event stay on the thread that raised them. The think of an attacking NPC still changes its own aggro list and can still send packets besides those steps; only those steps are held back. The target of the actor is one of the steps: a think that sets it for a cast and gives it back does so on the world thread, in that order, and a cast is made on the target the think asked for. The reuse ticks and the corpse decay that a cast brings with it happen just before that cast and only if it is made; a move toward a target that is refused no longer erases the move before it. A walker whose move was dropped goes back one node and walks again. No load measurement has been made yet.

## [3.3.2] - 2026-12-14

### Added

- The release page carries `l2jfree-VERSION-smoke.jar` and its checksum: the smoke client of the pipeline run that tested the released image. A host that has only the compose bundle can run the same client against it.

### Changed

- A small adena gain and an untraced decrease of a stack (ammunition, shots) are no longer written on every fifth or tenth game tick, which left the database behind by an arbitrary amount. The periodic save of the player writes every item that changed since its last write, so a crash loses at most one `CharacterDataStoreInterval` of such changes. Everything else is written when it happens, as before.
- A monster no longer holds a target it cannot see. When the target is within reach by distance but behind a wall, `doAttack` refused the hit and sent the monster back to ACTIVE, from where the next think took the same target again, so it neither attacked nor gave up. The monster now drops that target, as a siege guard does, and takes the next most hated one or returns home.
- The save at logout, restart and a dropped connection no longer stands in JDBC on the world thread. The world thread claims the row and copies the character, a virtual thread writes the copy (three attempts, as before), and the character is deleted, the connection closed, or the character list sent on the world thread after the write. A closed background pool at shutdown writes in place, so a claimed row is never left unwritten.
- The character list (restart, creation, deletion, restore, previous state) is read on a virtual thread and sent from there, so the world thread no longer stands in JDBC for it. The list of a restart and of a creation follows the save of the character that left. A blocked account that selects a character is saved and deleted in the background as well.
- A monster that moves its hate to the second most hated target needs sight of it.
- A faction call also needs the helper to see the attacker, not only the caller to see the helper.
- The primary target of an area skill that an NPC casts (`TARGET_AREA`, `TARGET_FRONT_AREA`, `TARGET_BEHIND_AREA`, `TARGET_AREA_UNDEAD`) must be in sight, as for a single-target skill. Players are not changed.

### Fixed

- A controllable mob cast its skills when it could not pay for them (the mana check was reversed) and did not when it could.
- The save of an item container copies its item list under the container monitor before it writes, so an item added or removed on the world thread during a background save can no longer break the walk over the list.

## [3.3.1] - 2026-11-25

### Changed

- Movement, knownlist, effects, AI and client packet logic share one platform thread, so two tasks cannot write one creature at the same time. Scheduled database work (global tasks, the item flush, dropped items, the game clock, character load) runs on virtual threads and does not hold a player or item monitor. One session has one character load: disconnect or a newer selection drops it, and a dropped load is not entered and does not disconnect a character the replacement already entered. An item insert writes its augmentation and elemental attribute on the same connection; a change during the write cannot turn the next write into a duplicate insert or an update of a missing row, and a queued write cannot land after a newer one. A rift tick, an Olympiad step, a Festival step and a GM command apply as one step on the world thread, and that step does not wait for the world while holding a creature monitor. Logout's save is the one that is written; a later snapshot does not replace it and a skipped snapshot is not reported as saved. A handed-off world step reports the failure it threw, and a closed world or an interrupt finishes the wait. `BaseThreadPoolSize` and `ExtraThreadPerCore` are no longer read.
- Several actions still wait for the database on the world thread: a logout's own save, the commit of a multisell exchange, an admin command, and the creation of a character. A slow database holds the other world tasks for that time. A task started through the thread pool that runs longer than five seconds is logged, and an admin command that runs that long tells the GM. No load measurement of this has been made yet.

### Fixed

- A packet that writes no byte, as one does when its player left after it was queued, is not sent as an empty frame. The client no longer reads a frame with nothing in it after a logout.
- The autosave copies the character row, the subclasses, the cooldowns and the effects on the world thread, where they change, and writes that copy in the background. A summoned pet is still read by the write, and so is the inventory when `UpdateItemsOnCharStore` is on; it is off by default. A character that already left the world is not saved again on disconnect, so no lost save is logged for it. A background task that wakes up while the server stops is skipped quietly, and a global task whose previous run is still going logs that its run was skipped.

## [3.3.0] - 2026-11-14

### Added

- The server reaches readiness on an empty or partial world and logs each missing component. A missing datapack or catalog directory stops startup and names the configuration key and path.
- The image check fails when a datapack script fails to load.

### Changed

- Vitality is off by default, so kill rewards follow the configured rates without a vitality bonus; set `EnableVitality = True` in `vitality.properties` to bring it back.
- The image is published for linux/arm64 as well as linux/amd64; its base is Debian 13 slim instead of Arch Linux. The distribution adds the native network transports for linux/arm64. Security updates published for that Debian release are applied at build time; the base snapshot stays pinned.
- An ordinary monster's rewards reflect the contribution of each solo player or party. Experience and SP are proportional to actual HP damage. Coins and items use contribution weighted by level, with a participation threshold of 10% of the total weight; a solo player or party with at least 60% of the total weight receives the items. Players far above the monster's level have less loot weight. Within a party, experience, SP, and coins are shared equally; items follow the party's loot rules. Only players alive and within reward range when the monster dies receive rewards. A party that is the only side is paid at the moment of death.
- Loading an inventory skips an item whose template is missing, logs one warning, and keeps its database row.
- Flyway sets the session notice level in a callback instead of `initSql`.
- The Java engine moved to `engine/java`; module artifacts keep their names. The datapack remains a reactor module and is packed in the distribution.
- Added the command that verifies a release archive against its Sigstore bundle to the security policy.
- Added a one-sentence description to the front page; removed its support notice, which the security policy already states.
- Replaced the front page cards with six engineering decisions and how each is enforced, placed before the architecture; removed the stack line from the banner.
- Linked the project site at https://l2go.github.io/l2jfree/ from the front page (the banner, a badge, the navigation, and the line under the engineering cards), from the release bundle guide, and from the notes of every release.
- Named NCSOFT Corporation as the owner of the Lineage II and NCSOFT trademarks on the front page and in the release bundle, and stated that the project is independent, adds no game content, and does not modify or distribute the game client.

### Fixed

- A merchant can trade in a world without castles.
- A broken extensions file is reported as broken rather than missing.
- Killing a monster gave no experience or SP.
- A party share of experience was applied twice, and a party lost the coins left over from an equal split.
- Entering the world failed without a dimensional rift and logged errors for lairs without a zone and for castles without a zone. The hourly door task logged an error when its door was absent.
- A script rejected before loading, such as a Java script without bytecode, was missing from the loading summary.
- Releases are titled by their tag, for example `v3.1.1`, instead of `Platform 3.1.1`.

### Removed

- `UPSTREAM_README.md`; it remains in the history.

## [3.1.1] - 2026-10-12

Gameplay is unchanged from 3.1.0. This release updates documentation and delivery checks.

### Changed

- Pinned GitHub Actions by commit; Dependabot maintains the pins.
- Made the container package public, including `edge` and release images.
- Shortened the README, deploy guides, security policy, and contributing rules.
- Added CI checks for the configuration commands in the deploy guides.
- Added `l2jfree-<version>-compose.tar.gz.sigstore.json` beside the release archive and checksum.
- Limited image-retention write permissions to the cleanup job.
- Removed `maven-wrapper.jar`; the wrapper downloads Maven directly.

### Fixed

- The backup command of the release guide uses `-T` and dumps only `login` and `world`, as the restore expects.

### Removed

- Obsolete 2.x guides and duplicated plans, design records, and reports.

## [3.1.0] - 2026-10-12

### Fixed

- Login refusals no longer close a newer connection. Password changes check the verified hash; remote administration receives its generated password; security cards require the configured id.
- Disconnect saves rejoin the packet queue. Pets are marked saved only after a successful insert.
- Fixed item-weight overflow and NPC sales above the adena limit.
- Fixed stock reservation and refunds for failed NPC purchases. Buy stores validate the selected item and the buyer's capacity, and refund failed transfers.
- Failed trades roll back transferred items and no longer report success. Manufacture accepts only recipes listed by the shop.
- Manor orders validate the castle, sale limits, price range, and reward type.
- Failed character creation releases the name. Subclass replacement is transactional; failed deletion preserves the subclass; effects remain on the old class until restoration.
- Party-room joins update the waiting list only after taking a seat; broadcasts use a stable member list. Clan rosters are visible only to allies and GMs.

## [3.0.0] - 2026-10-12

A 2.x database cannot be migrated; start with a fresh database.

### Added

- A `linux/amd64` Docker image on pinned Arch Linux and Temurin 25, delivered with Docker Compose. Login and world run in one JVM on ports 2106 and 7777.
- PostgreSQL 18, separate database roles, startup migrations, and atomic saves. Game content is loaded into `catalog`; players, items, and clans are stored in `world`.
- A typed login/world contract, architecture checks, and a startup lock against a second server using the database.
- Integration tests, SQL preparation and JDBC type checks, and a generated data dictionary checked in CI.
- Signed `edge` and `sha-*` images with SBOMs and provenance; retention of `sha-*` images for 30 days.
- Release verification, image scanning, a compose bundle pinned by digest, and publication after maintainer approval.
- CI checks for concurrent clients, role isolation, datapack script loading, restart persistence, configuration overrides, backup/restore, image updates, and graceful shutdown.
- Configuration overrides, connection limits, a 60-second container stop timeout, and a 30-second client shutdown grace period.
- Query statistics and slow-query plans, incident capture, startup measurements, and a rolling 12-hour flight recording capped at 256 MB.
- Security and contribution policies, issue forms, code owners, scanning, Dependabot updates, and documentation link checks.
- Design records, architecture views, plans, and reports, later removed in 3.1.1.
- Secure random session keys and generated administration passwords. Passwords use salted PBKDF2-HMAC-SHA256 with 600,000 iterations; legacy account hashes are upgraded at login.

### Changed

- Replaced MySQL with PostgreSQL and separate module roles; database passwords are generated on first start.
- Combined login and world into one service. Deployment uses Docker Desktop, Colima, or Docker Engine.
- Enabled epoll by default with an executable directory for native libraries; unavailable transports stop startup. G1 without an AOT cache is the default.
- An online world reports its age limit in the server list; before, it reported none.

### Fixed

- Restored datapack script initialization with Jython 2.7.4 and checked script loading in CI.
- Fixed shutdown loops and concurrent collection changes affecting raids, Olympiad, parties, petitions, sieges, items, warehouses, scripts, and quest timers.
- Fixed lost connection-count updates, empty NPC skill handling, and SQL parameter/type mismatches.
- Restored server logs to container output. Packet queues no longer leave packets unread; periodic tasks continue after a logged error.
- Fixed Tower of Naia door lists, Benom spawns and siege timers, quest timer collisions, blocking quest handlers, and stale quest spawns.
- Fixed GM checks and connection leaks in telnet administration, and custom drops missing after an NPC reload.
- Fixed pet creation, rolled-back saves, stale character names, duplicate Olympiad registration, and repeated player deletion. Shutdown flushes the remaining SQL queue.
- Login updates preserve concurrent bans and passwords; stale disconnects no longer remove newer sessions. Failed character creation replies and releases its id.
- Subclass saves no longer change the live class index. Failed item saves preserve rows and save flags for retry.
- Password comparisons check the whole value in constant time; an empty stored hash no longer accepts every password.

### Removed

- MySQL, its installers, SQL files, update scripts, backups, table optimizer, and Liquibase compatibility test.
- Separate module distributions, launchers, the login/world socket protocol, server registration, hex ids, and login telnet status.
- Windows packaging, the 2.x release job, the dead HTTP dependency repository, and optional 2.x content mods.
- Factions, community-board item auctions, deleted-mail archives, the Rebuild id factory, the Compaction option, and the Olympiad start-values file.

## [2.5.0] - 2026-10-05

Final 2.x release: Java 25 bytecode, HikariCP, Jython 2.7.5b1, Logback configuration,
the bundled datapack, CI unit tests, and dependency upgrades. See the
[release](https://github.com/l2go/l2jfree/releases/tag/v2.5.0).

[Unreleased]: https://github.com/l2go/l2jfree/compare/v3.3.3...HEAD
[3.3.3]: https://github.com/l2go/l2jfree/compare/v3.3.2...v3.3.3
[3.3.2]: https://github.com/l2go/l2jfree/compare/v3.3.1...v3.3.2
[3.3.1]: https://github.com/l2go/l2jfree/compare/v3.3.0...v3.3.1
[3.3.0]: https://github.com/l2go/l2jfree/compare/v3.1.1...v3.3.0
[3.1.1]: https://github.com/l2go/l2jfree/compare/v3.1.0...v3.1.1
[3.1.0]: https://github.com/l2go/l2jfree/compare/v3.0.0...v3.1.0
[3.0.0]: https://github.com/l2go/l2jfree/compare/v2.5.0...v3.0.0
[2.5.0]: https://github.com/l2go/l2jfree/releases/tag/v2.5.0
