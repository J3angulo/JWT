package ec.edu.proyectojwt.dao;
import ec.edu.proyectojwt.config.AppConfig;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;
public class SaldoDAO {
 public List<Map<String,Object>> consultar(String username) throws Exception {
  String driver=AppConfig.get("SALDO_DB_DRIVER","org.postgresql.Driver");
  Class.forName(driver);
  String sql=AppConfig.get("SALDO_SQL","");
  if(sql.isBlank()) throw new IllegalStateException("Configure SALDO_SQL");
  List<Map<String,Object>> out=new ArrayList<>();
  try(Connection c=DriverManager.getConnection(AppConfig.get("SALDO_DB_URL",""),AppConfig.get("SALDO_DB_USER",""),AppConfig.get("SALDO_DB_PASSWORD",""));
      PreparedStatement ps=c.prepareStatement(sql)){
   ps.setString(1,username);
   try(ResultSet rs=ps.executeQuery()){
    while(rs.next()){
     Map<String,Object> row=new LinkedHashMap<>();
     row.put("titular",rs.getString("titular")); row.put("cuenta",rs.getString("cuenta"));
     BigDecimal saldo=rs.getBigDecimal("saldo"); row.put("saldo",saldo);
     row.put("moneda",rs.getString("moneda")); out.add(row);
    }
   }
  }
  return out;
 }
}