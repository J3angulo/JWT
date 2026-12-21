package ec.edu.proyectojwt.config;
import java.io.InputStream;
import java.util.Properties;
public final class AppConfig {
 private static final Properties P = new Properties();
 static { try (InputStream in=AppConfig.class.getClassLoader().getResourceAsStream("app.properties")) { if(in!=null) P.load(in); } catch(Exception e){ throw new ExceptionInInitializerError(e); } }
 private AppConfig(){}
 public static String get(String k,String d){ String v=System.getenv(k); if(v==null||v.isBlank()) v=P.getProperty(k,d); return v; }
}