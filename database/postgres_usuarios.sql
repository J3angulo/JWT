-- Ejecutar conectado como postgres o como un administrador de PostgreSQL.
-- Si jeangulo ya existe, el bloque no lo vuelve a crear ni cambia su contraseña.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'jeangulo') THEN
        CREATE ROLE jeangulo LOGIN PASSWORD '1234';
    END IF;
END
$$;

-- Ejecutar CREATE DATABASE solo si TallerJwt todavía no existe.
-- CREATE DATABASE "TallerJwt" OWNER jeangulo;
-- Si la base ya existe, ejecutar desde esa base como administrador:
-- ALTER DATABASE "TallerJwt" OWNER TO jeangulo;
-- GRANT CONNECT, TEMPORARY ON DATABASE "TallerJwt" TO jeangulo;

-- Conectarse a la base TallerJwt y ejecutar el resto como administrador o jeangulo:
CREATE TABLE IF NOT EXISTS public.usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(60) UNIQUE NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(30) NOT NULL DEFAULT 'USER',
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

GRANT USAGE, SELECT ON SEQUENCE public.usuarios_id_seq TO jeangulo;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.usuarios TO jeangulo;

-- Para crear el usuario de aplicación:
-- 1) Ejecutar GenerarHash.java (Run File) en NetBeans; genera BCrypt para 1234.
-- 2) Copiar el hash impreso y ejecutar:
-- INSERT INTO public.usuarios(username, password_hash, rol, activo)
-- VALUES ('jeangulo', '<PEGAR_HASH_BCRYPT>', 'ADMIN', TRUE)
-- ON CONFLICT (username) DO UPDATE SET
--   password_hash = EXCLUDED.password_hash,
--   rol = EXCLUDED.rol,
--   activo = EXCLUDED.activo;
