package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Repository
public class ItemPedidoDAO {
    private final CadastroRepository acesso;

    public ItemPedidoDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public List<Map<String, Object>> listar(int id) {
        return acesso.listar("SELECT i.a05_iditempedido AS id_item, i.a03_idproduto AS id_produto, pr.a03_nome AS produto, "
                + "i.a05_quantidade AS quantidade, i.a05_preco_unitario AS preco_unitario, i.a05_valor_subtotal AS subtotal "
                + "FROM itempedido05 i JOIN produto03 pr ON pr.a03_idproduto=i.a03_idproduto "
                + "WHERE i.a04_idpedido=? ORDER BY i.a05_iditempedido", id);
    }

    public Map<String, Object> buscarProduto(int id, int produto) {
        return acesso.unico("SELECT TOP 1 a05_iditempedido AS id_item, a05_quantidade AS quantidade FROM itempedido05 WHERE a04_idpedido=? AND a03_idproduto=? ORDER BY a05_iditempedido", id, produto);
    }

    public int inserir(int id, int produto, int quantidade, BigDecimal preco, BigDecimal subtotal) {
        return acesso.executar("INSERT INTO itempedido05(a04_idpedido,a03_idproduto,a05_quantidade,a05_preco_unitario,a05_valor_subtotal) VALUES (?,?,?,?,?)", id, produto, quantidade, preco, subtotal);
    }

    public Map<String, Object> buscarTravado(int item, int id) {
        return acesso.unico("SELECT a03_idproduto AS id_produto, a05_quantidade AS quantidade FROM itempedido05 WITH (UPDLOCK, ROWLOCK) "
                + "WHERE a05_iditempedido=? AND a04_idpedido=?", item, id);
    }

    public int alterarQuantidade(int quantidade, int quantidadeSubtotal, int item, int id) {
        return acesso.executar("UPDATE itempedido05 SET a05_quantidade=?, a05_valor_subtotal=a05_preco_unitario*? WHERE a05_iditempedido=? AND a04_idpedido=?", quantidade, quantidadeSubtotal, item, id);
    }

    public Map<String, Object> buscarParaRemover(int item, int id) {
        return acesso.unico("SELECT a03_idproduto AS id_produto FROM itempedido05 WITH (UPDLOCK, ROWLOCK) WHERE a05_iditempedido=? AND a04_idpedido=?", item, id);
    }

    public int remover(int item, int id) {
        return acesso.executar("DELETE FROM itempedido05 WHERE a05_iditempedido=? AND a04_idpedido=?", item, id);
    }

    public Map<String, Object> buscarPrimeiro(int id) {
        return acesso.unico("SELECT TOP 1 a05_iditempedido FROM itempedido05 WHERE a04_idpedido=?", id);
    }

    public List<Map<String, Object>> agruparQuantidades(int id) {
        return acesso.listar("SELECT a03_idproduto AS id_produto, SUM(a05_quantidade) AS quantidade FROM itempedido05 "
                + "WHERE a04_idpedido=? GROUP BY a03_idproduto ORDER BY a03_idproduto", id);
    }
}
