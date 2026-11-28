package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class FuncionarioDAO {
    private final CadastroRepository acesso;

    public FuncionarioDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public Map<String, Object> buscarAtivo(int id) {
        return acesso.unico("SELECT a01_idfuncionario FROM funcionario01 WHERE a01_idfuncionario=? AND a01_ativo=1", id);
    }

    public List<Map<String, Object>> listar() {
        return acesso.listar("SELECT a01_idfuncionario AS id_usuario, a01_nome AS nome, a01_cargo AS cargo, a01_ativo AS ativo FROM funcionario01 ORDER BY a01_nome");
    }

    public int inserir(String nome, String cargo, String login, String senha, Boolean ativo) {
        return acesso.inserir("INSERT INTO funcionario01(a01_nome,a01_cargo,a01_login,a01_senha,a01_ativo) VALUES (?,?,?,?,?)", nome, cargo, login, senha, ativo);
    }

    public int editar(String nome, String cargo, Boolean ativo, int id) {
        return acesso.executar("UPDATE funcionario01 SET a01_nome=?,a01_cargo=?,a01_ativo=? WHERE a01_idfuncionario=?", nome, cargo, ativo, id);
    }

    public Map<String, Object> buscarLogin(String login) {
        return acesso.unico("SELECT TOP 1 a01_idfuncionario FROM funcionario01 WHERE a01_login=?", login);
    }
}
