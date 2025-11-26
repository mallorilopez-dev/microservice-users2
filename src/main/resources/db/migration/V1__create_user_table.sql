CREATE TABLE IF NOT EXISTS user_table (
    user_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50),
    document VARCHAR(20),
    phone VARCHAR(20),
    birth_date VARCHAR(20),
    email VARCHAR(100),
    password VARCHAR(100),
    role VARCHAR(20),
    id_rol BIGINT
);

