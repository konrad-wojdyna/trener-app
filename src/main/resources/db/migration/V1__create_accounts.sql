CREATE TABLE accounts (
    id            uuid         PRIMARY KEY DEFAULT uuidv7(),
    email         varchar(254) NOT NULL,
    password_hash varchar(255) NOT NULL,
    role          varchar(20)  NOT NULL CHECK (role IN ('TRAINER', 'CLIENT')),
    blocked       boolean      NOT NULL DEFAULT false
);

-- R-01: e-mail is unique regardless of letter case
CREATE UNIQUE INDEX accounts_email_lower_key ON accounts (lower(email));
