
-- USERS
-- non-encrypted using https://bcrypt-generator.com/
INSERT INTO security_user (id, username, password, first_name, last_name) VALUES
(1,  'admin', '$2a$12$Toyrrj8ruHWasXJCBky3JuzPXrq3fDCEJmV5cMxssH0HhKSv5P64e', 'Administrator', 'Adminstrator'),
(2,  'user_test', '$2a$12$Toyrrj8ruHWasXJCBky3JuzPXrq3fDCEJmV5cMxssH0HhKSv5P64e', 'User', 'User');

-- ROLES
INSERT INTO user_role(user_id, role_id) VALUES
 (1, 1), -- give admin ROLE_ADMIN
 (2, 2);  -- give Joe ROLE_USER

