CREATE TABLE accounts (
    id            uuid         PRIMARY KEY DEFAULT uuidv7(),
    -- R-01: e-mail is unique regardless of letter case. The application stores it in lower case,
    -- the CHECK guarantees it, so a plain unique index is enough and WHERE email = ? can use it.
    email         varchar(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash varchar(255) NOT NULL,
    role          varchar(20)  NOT NULL CHECK (role IN ('TRAINER', 'CLIENT')),
    blocked       boolean      NOT NULL DEFAULT false
);
