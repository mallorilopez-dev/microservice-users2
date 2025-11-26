CREATE TABLE IF NOT EXISTS role_table (
    role_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

INSERT INTO role_table (name, description) VALUES
  ('ADMINISTRADOR', 'System administrator with full permissions'),
  ('PROPIETARIO', 'Owner role, typically a business or restaurant owner'),
  ('EMPLEADO', 'Employee role with limited management permissions'),
  ('CLIENTE', 'Customer role with access to ordering and basic functionality')
ON CONFLICT (name) DO NOTHING;

