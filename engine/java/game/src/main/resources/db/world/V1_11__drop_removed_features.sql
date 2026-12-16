-- Drops the tables of features the server no longer has: the community board (forums, topics, posts, mail and the
-- changelog page), the wedding, the adena lottery and the PvP events that a GM configured (Capture the Flag, Team versus
-- Team, Deathmatch and the VIP escort). The rows are not kept: nothing reads them any more.

DROP TABLE forum_post;
DROP TABLE forum_topic;
DROP TABLE forum;
DROP TABLE player_mail;
DROP TABLE changelog_entry;
DROP TABLE couple;
DROP TABLE lottery_round;
DROP TABLE ctf_event_team;
DROP TABLE ctf_event;
DROP TABLE tvt_event_team;
DROP TABLE tvt_event;
DROP TABLE dm_event;
DROP TABLE vip_event_route;
