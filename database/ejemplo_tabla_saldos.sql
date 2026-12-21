-- SOLO EJEMPLO DE ESTRUCTURA. No ejecutar si ya existe la tabla real del proyecto.
CREATE TABLE cuentas_demo (
 id BIGSERIAL PRIMARY KEY,
 usuario VARCHAR(60) NOT NULL,
 titular VARCHAR(120) NOT NULL,
 numero_cuenta VARCHAR(40) NOT NULL,
 saldo_disponible NUMERIC(14,2) NOT NULL,
 moneda VARCHAR(10) NOT NULL DEFAULT 'USD'
);
