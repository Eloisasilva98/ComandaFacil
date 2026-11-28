package br.com.comandafacil.repository;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.*;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;
@Repository public class CadastroRepository {
 private final JdbcTemplate db; public CadastroRepository(JdbcTemplate db){this.db=db;}
 public List<Map<String,Object>> listar(String sql,Object... args){return db.queryForList(sql,args);}
 public Map<String,Object> unico(String sql,Object... args){return db.query(sql,rs->rs.next()?linha(rs):null,args);}
 private Map<String,Object> linha(ResultSet rs)throws SQLException{var md=rs.getMetaData();Map<String,Object> m=new LinkedHashMap<>();for(int i=1;i<=md.getColumnCount();i++)m.put(md.getColumnLabel(i),rs.getObject(i));return m;}
 public int executar(String sql,Object... args){return db.update(sql,args);}
 public int inserir(String sql,Object... args){var key=new GeneratedKeyHolder();db.update(c->{var ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);for(int i=0;i<args.length;i++)ps.setObject(i+1,args[i]);return ps;},key);return Objects.requireNonNull(key.getKey()).intValue();}
}
