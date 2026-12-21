package ec.edu.proyectojwt.util;
import org.mindrot.jbcrypt.BCrypt;
public class GenerarHash {
 public static void main(String[] args) {
  String password = args.length > 0 ? args[0] : "1234";
  System.out.println(BCrypt.hashpw(password, BCrypt.gensalt(10)));
 }
}