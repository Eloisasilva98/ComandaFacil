package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class RelatorioDAO {
    private final CadastroRepository acesso;

    public RelatorioDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public Map<String, Object> resumo() {
        return acesso.unico("SELECT "
                + "(SELECT COUNT(*) FROM pedido04 WHERE a04_status IN ('ABERTA','EM_PRODUCAO')) AS comandas_ativas, "
                + "(SELECT COUNT(*) FROM pedido04 WHERE a04_status='FECHADA') AS vendas_concluidas, "
                + "(SELECT ISNULL(SUM(g.a06_valor),0) FROM pagamento06 g JOIN pedido04 p ON p.a04_idpedido=g.a04_idpedido WHERE p.a04_status='FECHADA') AS faturamento, "
                + "(SELECT COUNT(*) FROM produto03 WHERE a03_estoque_atual<=10) AS produtos_estoque_baixo");
    }

    public List<Map<String, Object>> ranking() {
        return acesso.listar("SELECT TOP 10 pr.a03_idproduto AS id_produto, pr.a03_nome AS nome, SUM(i.a05_quantidade) AS quantidade_vendida, SUM(i.a05_valor_subtotal) AS receita "
                + "FROM itempedido05 i JOIN pedido04 p ON p.a04_idpedido=i.a04_idpedido JOIN produto03 pr ON pr.a03_idproduto=i.a03_idproduto "
                + "WHERE p.a04_status='FECHADA' GROUP BY pr.a03_idproduto, pr.a03_nome ORDER BY quantidade_vendida DESC");
    }

    public List<Map<String, Object>> vendas() {
        return acesso.listar("SELECT TOP 30 CAST(p.a04_data_fechamento AS DATE) AS dia, COUNT(DISTINCT p.a04_idpedido) AS quantidade_vendas, SUM(g.a06_valor) AS faturamento "
                + "FROM pedido04 p JOIN pagamento06 g ON g.a04_idpedido=p.a04_idpedido "
                + "WHERE p.a04_status='FECHADA' GROUP BY CAST(p.a04_data_fechamento AS DATE) ORDER BY dia DESC");
    }
}
