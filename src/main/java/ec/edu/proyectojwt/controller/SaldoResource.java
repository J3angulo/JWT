package ec.edu.proyectojwt.controller;
import ec.edu.proyectojwt.dao.SaldoDAO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.container.*;
import java.util.*;
@Path("/secure") @Produces(MediaType.APPLICATION_JSON)
public class SaldoResource {
 @Context private ContainerRequestContext request;
 @GET @Path("/saldos")
 public Response saldos(){
  String username=(String)request.getProperty("jwt.username");
  try { return Response.ok(Map.of("usuario",username,"saldos",new SaldoDAO().consultar(username))).build(); }
  catch(Exception e){ e.printStackTrace(); return Response.status(503).entity(Map.of("error","No se pudo consultar la base del proyecto complejo. Revise SALDO_DB_* y SALDO_SQL.")).build(); }
 }
}