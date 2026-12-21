package ec.edu.proyectojwt.controller;

import ec.edu.proyectojwt.dao.UsuarioDAO;
import ec.edu.proyectojwt.model.Usuario;
import ec.edu.proyectojwt.service.JwtService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.LinkedHashMap;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public static class Login {
        private String username;
        private String password;
        public Login() {}
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    @POST
    @Path("/login")
    public Response login(Login data) {
        if (data == null || data.getUsername() == null || data.getPassword() == null
                || data.getUsername().trim().isEmpty() || data.getPassword().isEmpty()) {
            return error(400, "Complete usuario y contraseña");
        }

        try {
            Usuario usuario = usuarioDAO.buscar(data.getUsername());
            if (usuario == null || !usuario.activo() || usuario.hash() == null
                    || !BCrypt.checkpw(data.getPassword(), usuario.hash())) {
                return error(401, "Usuario o contraseña incorrectos");
            }

            String token = JwtService.create(usuario.username(), usuario.rol());
            Map<String, Object> respuesta = new LinkedHashMap<>();
            respuesta.put("token", token);
            respuesta.put("usuario", usuario.username());
            return Response.ok(respuesta).build();
        } catch (Exception e) {
            e.printStackTrace();
            return error(500, "Error al validar usuario. Revise el driver JDBC, app.properties y la tabla usuarios.");
        }
    }

    private Response error(int status, String mensaje) {
        return Response.status(status).entity(Map.of("error", mensaje)).build();
    }
}
