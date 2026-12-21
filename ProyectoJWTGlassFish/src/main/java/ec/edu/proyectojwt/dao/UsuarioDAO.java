package ec.edu.proyectojwt.dao;

import ec.edu.proyectojwt.config.AppConfig;
import ec.edu.proyectojwt.model.Usuario;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Acceso a la base de autenticación PostgreSQL. */
public class UsuarioDAO {

    public Usuario buscar(String username) throws Exception {
        String driver = AppConfig.get("AUTH_DB_DRIVER", "org.postgresql.Driver");
        Class.forName(driver);

        String sql = "SELECT username, password_hash, rol, activo "
                   + "FROM usuarios WHERE username = ?";

        try (Connection con = DriverManager.getConnection(
                    AppConfig.get("AUTH_DB_URL", "jdbc:postgresql://localhost:5432/TallerJwt"),
                    AppConfig.get("AUTH_DB_USER", "jeangulo"),
                    AppConfig.get("AUTH_DB_PASSWORD", "1234"));
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Usuario(
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("rol"),
                    rs.getBoolean("activo")
                );
            }
        }
    }
}
