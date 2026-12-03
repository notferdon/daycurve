INSERT INTO competency (id, name) VALUES
    (1, 'Backend'),
    (2, 'Frontend'),
    (3, 'UX'),
    (4, 'Test');

INSERT INTO project (id, name, start_date, end_date) VALUES
    (1, 'Webshop launch', '2026-01-05', '2026-01-16');

INSERT INTO project_capacity (project_id, competency_id, hours_per_day) VALUES
    (1, 1, 3.00),
    (1, 2, 5.00);

INSERT INTO subproject (id, project_id, name, start_date, end_date) VALUES
    (1, 1, 'Checkout', '2026-01-05', '2026-01-09'),
    (2, 1, 'Product pages', '2026-01-05', '2026-01-16');

INSERT INTO task (id, subproject_id, competency_id, name, estimated_hours, start_date, end_date) VALUES
    (1, 1, 2, 'Payment', 30.00, '2026-01-05', '2026-01-09'),
    (2, 2, 1, 'Catalogue', 40.00, '2026-01-05', '2026-01-16');

INSERT INTO app_user (id, username, password_hash, role) VALUES
    (1, 'editor', '$2a$10$dI98GZUlz61ZqDU5OxeVouWDkygvHeS252pX.9YNph7IDDCTXr2Lq', 'EDITOR'),
    (2, 'viewer', '$2a$10$mDrgfnNAM3qsCXl8ISsIueA3BLw5OiD5JdaF2kTm0JuQcsc80apMG', 'VIEWER');
