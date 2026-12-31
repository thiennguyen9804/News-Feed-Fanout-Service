CREATE TABLE users
(
    id         VARCHAR(255) PRIMARY KEY,
    username   VARCHAR(255),
    avatar_url VARCHAR(255)
);

CREATE TABLE user_settings
(
    user_id    VARCHAR(255) PRIMARY KEY,
    visibility VARCHAR(255)
);

CREATE TABLE user_settings_muted_user_ids
(
    user_id        VARCHAR(255) NOT NULL,
    muted_user_ids VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, muted_user_ids)
);

CREATE TABLE user_settings_blocked_user_ids
(
    user_id          VARCHAR(255) NOT NULL,
    blocked_user_ids VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, blocked_user_ids)
);