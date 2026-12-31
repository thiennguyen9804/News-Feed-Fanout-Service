INSERT INTO users (id, username, avatar_url)
VALUES
    ('seed-author', 'seed-author', NULL),
    ('seed-follower', 'seed-follower', NULL)
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_settings (user_id, visibility)
VALUES ('seed-follower', 'public')
ON CONFLICT (user_id) DO NOTHING;