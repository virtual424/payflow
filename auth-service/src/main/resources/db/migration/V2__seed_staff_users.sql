INSERT INTO users (id, email, password_hash, full_name, status, version, created_at, updated_at,
                   created_by, updated_by)
VALUES ('00000000-0000-0000-0000-000000000001', 'admin@payflow.dev',
        '$2a$12$bp8Q8mgp7Y9T79FEsZ12heIHZRlxm03MM5ztkv3d1JE4QWjPMzJEa', 'PayFlow Admin', 'ACTIVE', 0,
        now(), now(), 'flyway', 'flyway'),
       ('00000000-0000-0000-0000-000000000002', 'support@payflow.dev',
        '$2a$12$bp8Q8mgp7Y9T79FEsZ12heIHZRlxm03MM5ztkv3d1JE4QWjPMzJEa', 'PayFlow Support', 'ACTIVE',
        0, now(), now(), 'flyway', 'flyway');
INSERT INTO user_roles (user_id, role_id)
VALUES ('00000000-0000-0000-0000-000000000001', 4),
       ('00000000-0000-0000-0000-000000000002', 3);