DROP TABLE IF EXISTS user_settings_muted_user_ids;
DROP TABLE IF EXISTS user_settings_blocked_user_ids;

INSERT INTO users (id, username, avatar_url)
VALUES
    ('seed-muted-follower', 'seed-muted-follower', NULL),
    ('seed-blocked-follower', 'seed-blocked-follower', NULL)
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_settings (user_id, visibility)
VALUES
    ('seed-muted-follower', 'public'),
    ('seed-blocked-follower', 'public')
ON CONFLICT (user_id) DO NOTHING;