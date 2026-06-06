-- Admin User
-- Password is 'password' encoded with BCrypt strength 10: $2a$10$XURPShQNCsLjp1ESc2laoObo9QZDhxz73hJPaEv7/cBha4pk0AgP.
INSERT INTO users (id, username, email, password_hash, full_name, role, active, created_at, updated_at)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'admin',
    'admin@oms.com',
    '$2a$10$XURPShQNCsLjp1ESc2laoObo9QZDhxz73hJPaEv7/cBha4pk0AgP.',
    'System Administrator',
    'ADMIN',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Creator User (password)
INSERT INTO users (id, username, email, password_hash, full_name, role, active, created_at, updated_at)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    'creator',
    'creator@oms.com',
    '$2a$10$XURPShQNCsLjp1ESc2laoObo9QZDhxz73hJPaEv7/cBha4pk0AgP.',
    'Order Creator',
    'CREATOR',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Purchaser User (password)
INSERT INTO users (id, username, email, password_hash, full_name, role, active, created_at, updated_at)
VALUES (
    '33333333-3333-3333-3333-333333333333',
    'purchaser',
    'purchaser@oms.com',
    '$2a$10$XURPShQNCsLjp1ESc2laoObo9QZDhxz73hJPaEv7/cBha4pk0AgP.',
    'Order Purchaser',
    'PURCHASER',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
