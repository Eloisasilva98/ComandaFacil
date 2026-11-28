package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class ClienteDAO {
    private final CadastroRepository acesso;

    public ClienteDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public List<Map<String, Object>> listar() {
        return acesso.listar("SELECT a02_idcliente AS id_cliente, a02_nome AS nome, a02_telefone AS telefone, a02_email AS email FROM cliente02 ORDER BY a02_nome, a02_idcliente");
    }

    public Map<String, Object> buscar(int id) {
        return acesso.unico("SELECT a02_idcliente FROM cliente02 WHERE a02_idcliente=?", id);
    }

    public int inserir(String nome, String telefone, String email) {
        return acesso.inserir("INSERT INTO cliente02(a02_nome,a02_telefone,a02_email) VALUES (?,?,?)", nome, telefone, email);
    }
}
