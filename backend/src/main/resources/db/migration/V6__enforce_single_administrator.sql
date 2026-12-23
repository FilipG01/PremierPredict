CREATE UNIQUE INDEX unique_administrator
    ON users(role)
    WHERE role = 'ADMIN';