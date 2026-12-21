package ec.edu.proyectojwt.security;
import ec.edu.proyectojwt.service.JwtService;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.*;
import java.io.IOException;
@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtFilter implements ContainerRequestFilter {
 @Override public void filter(ContainerRequestContext ctx) throws IOException {
  String path=ctx.getUriInfo().getPath();
  if(path.equals("auth/login")) return;
  String h=ctx.getHeaderString(HttpHeaders.AUTHORIZATION);
  if(h==null||!h.startsWith("Bearer ")){ ctx.abortWith(Response.status(401).entity("{\"error\":\"Token requerido\"}").type(MediaType.APPLICATION_JSON).build()); return; }
  try { var claims=JwtService.verify(h.substring(7)); ctx.setProperty("jwt.username",claims.getSubject()); ctx.setProperty("jwt.groups",claims.getStringListClaim("groups")); }
  catch(Exception e){ ctx.abortWith(Response.status(401).entity("{\"error\":\"Token inválido o expirado\"}").type(MediaType.APPLICATION_JSON).build()); }
 }
}