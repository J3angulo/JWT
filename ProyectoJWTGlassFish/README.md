# ProyectoJWTGlassFish (corregido)

Aplicación web Java Maven para GlassFish 8: login PostgreSQL, validación BCrypt, emisión JWT RS256 y endpoint protegido para consultar saldos desde una segunda base de datos.

## Requisitos
- JDK 17 (recomendado para GlassFish 8).
- Apache NetBeans con soporte Maven.
- GlassFish 8 instalado y registrado en NetBeans.
- PostgreSQL en `localhost:5432`.

## 1. Base de autenticación
La configuración predeterminada está en `src/main/resources/app.properties`:

- Base: `TallerJwt`
- Usuario de conexión: `jeangulo`
- Contraseña de conexión: `1234`

El usuario PostgreSQL `jeangulo` es distinto del usuario que inicia sesión en la aplicación, aunque aquí ambos tienen el mismo nombre.

En pgAdmin, conectado como administrador:
1. Abre `database/postgres_usuarios.sql`.
2. Ejecuta el bloque de creación del rol si aún no existe.
3. Si la base `TallerJwt` no existe, ejecuta por separado `CREATE DATABASE "TallerJwt" OWNER jeangulo;` (CREATE DATABASE no debe ejecutarse dentro de un bloque/transacción).
4. Si ya existe, puedes ejecutar `ALTER DATABASE "TallerJwt" OWNER TO jeangulo;` si deseas que `jeangulo` sea su propietario.
5. Conéctate a `TallerJwt` y ejecuta el `CREATE TABLE` y los `GRANT` del archivo.

Para crear el login `jeangulo` / `1234`:
1. En NetBeans abre `ec.edu.proyectojwt.util.GenerarHash.java` y usa **Run File**.
2. Copia el hash BCrypt que aparece en la salida.
3. En `database/postgres_usuarios.sql`, copia el INSERT comentado, reemplaza `<PEGAR_HASH_BCRYPT>` por el hash y ejecútalo conectado a `TallerJwt`.

La tabla usa `password_hash`, `rol` y `activo`. El DAO corregido consulta exactamente esas columnas.

## 2. Configuración
Edita `src/main/resources/app.properties` si tus credenciales o puertos son diferentes. El driver PostgreSQL se incluye como dependencia Maven dentro del WAR; no hace falta copiar manualmente el JAR a GlassFish.

La conexión de saldos es independiente. `SALDO_DB_URL`, `SALDO_DB_USER`, `SALDO_DB_PASSWORD` y `SALDO_SQL` son valores de ejemplo que debes sustituir por la base y consulta reales del otro proyecto. El login puede funcionar aunque todavía no configures esa segunda base; el botón de saldos devolverá un error 503 hasta configurarla.

## 3. Abrir y ejecutar
1. Descomprime el ZIP.
2. En NetBeans selecciona **File > Open Project** y abre la carpeta `ProyectoJWTGlassFish`.
3. Confirma que el servidor GlassFish 8 esté registrado y ejecutándose.
4. Clic derecho en el proyecto > **Clean and Build**.
5. Clic derecho > **Run**.
6. Abre `http://localhost:8080/ProyectoJWTGlassFish/`.
7. Inicia sesión con `jeangulo` / `1234` después de insertar el usuario BCrypt en PostgreSQL.

## Cambios realizados
- Se añadió el modelo `Usuario` que faltaba.
- Se unificó la firma `UsuarioDAO.buscar(String)` con el controlador.
- El DAO ahora lee `AUTH_DB_*` de `app.properties`, carga el driver JDBC y consulta `password_hash`.
- Se corrigió el login para validar BCrypt y emitir JWT.
- La lectura de llaves RSA ahora usa streams del classloader, compatible con recursos empaquetados en el WAR.
- Se añadió `AUTH_DB_DRIVER` a la configuración.

## Si algo falla
Consulta `C:\glassfish8\glassfish\domains\domain1\logs\server.log`. Si aparece `No suitable driver`, verifica que el WAR se haya reconstruido con Maven y que la dependencia PostgreSQL esté presente en `WEB-INF/lib`. Si el login devuelve 401, verifica que exista el usuario y que `password_hash` sea un hash BCrypt válido de `1234` y que `activo` sea TRUE.
