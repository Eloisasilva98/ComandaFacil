package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Repository
public class ProdutoDAO {
    private final CadastroRepository acesso;

    public ProdutoDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public Map<String, Object> buscarTravado(int id) {
        return acesso.unico("SELECT a03_idproduto, a03_preco AS preco, a03_estoque_atual AS estoque, CAST(a03_disponivel AS INT) AS disponivel "
                + "FROM produto03 WITH (UPDLOCK, ROWLOCK) WHERE a03_idproduto=?", id);
    }

    public int subtrairEstoque(int quantidade, int id) {
        return acesso.executar("UPDATE produto03 SET a03_estoque_atual=a03_estoque_atual-? WHERE a03_idproduto=?", quantidade, id);
    }

    public List<Map<String, Object>> listarCategorias() {
        return acesso.listar("SELECT DISTINCT a03_categoria AS nome FROM produto03");
    }

    public List<Map<String, Object>> listar() {
        return acesso.listar("SELECT a03_idproduto AS id_produto, a03_nome AS nome, a03_preco AS preco, "
                + "CAST(0 AS DECIMAL(10,2)) AS custo, a03_estoque_atual AS quantidade_estoque, "
                + "a03_categoria AS categoria FROM produto03 ORDER BY a03_nome");
    }

    public int inserir(String nome, String categoria, BigDecimal preco, int estoque) {
        return acesso.inserir("INSERT INTO produto03(a03_nome,a03_categoria,a03_preco,a03_estoque_atual,a03_disponivel) VALUES (?,?,?,?,1)", nome, categoria, preco, estoque);
    }

    public int editar(String nome, BigDecimal preco, String categoria, int id) {
        return acesso.executar("UPDATE produto03 SET a03_nome=?,a03_preco=?,a03_categoria=? WHERE a03_idproduto=?", nome, preco, categoria, id);
    }

    public int adicionarEstoque(int quantidade, int id) {
        return acesso.executar("UPDATE produto03 SET a03_estoque_atual=a03_estoque_atual+? WHERE a03_idproduto=?", quantidade, id);
    }
}
