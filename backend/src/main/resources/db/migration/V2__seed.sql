INSERT INTO areas (name) VALUES
    ('Perambur'),
    ('Ambattur'),
    ('Anna Nagar'),
    ('T. Nagar'),
    ('Adyar'),
    ('Velachery');

INSERT INTO teams (name, area_id)
SELECT 'Perambur Corporation Team', id FROM areas WHERE name = 'Perambur';

INSERT INTO teams (name, area_id)
SELECT 'Ambattur Corporation Team', id FROM areas WHERE name = 'Ambattur';

INSERT INTO teams (name, area_id)
SELECT 'Anna Nagar Corporation Team', id FROM areas WHERE name = 'Anna Nagar';

INSERT INTO teams (name, area_id)
SELECT 'T. Nagar Corporation Team', id FROM areas WHERE name = 'T. Nagar';

INSERT INTO teams (name, area_id)
SELECT 'Adyar Corporation Team', id FROM areas WHERE name = 'Adyar';

INSERT INTO teams (name, area_id)
SELECT 'Velachery Corporation Team', id FROM areas WHERE name = 'Velachery';

INSERT INTO users (name, email, password_hash, role, team_id)
SELECT 'Perambur Authority', 'authority.perambur@ecoquestra.local',
       '$2a$10$7EqJtq98hPqEX7fNZaFWoO5vHd5jK4fQa3zHKr7nV4F8yD8nQxH2K',
       'AUTHORITY', id FROM teams WHERE name = 'Perambur Corporation Team';

INSERT INTO users (name, email, password_hash, role, team_id)
SELECT 'Anna Nagar Authority', 'authority.annanagar@ecoquestra.local',
       '$2a$10$7EqJtq98hPqEX7fNZaFWoO5vHd5jK4fQa3zHKr7nV4F8yD8nQxH2K',
       'AUTHORITY', id FROM teams WHERE name = 'Anna Nagar Corporation Team';

INSERT INTO users (name, email, password_hash, role, team_id)
SELECT 'Adyar Authority', 'authority.adyar@ecoquestra.local',
       '$2a$10$7EqJtq98hPqEX7fNZaFWoO5vHd5jK4fQa3zHKr7nV4F8yD8nQxH2K',
       'AUTHORITY', id FROM teams WHERE name = 'Adyar Corporation Team';
