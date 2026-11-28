package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class PedidoDAO {
    private final CadastroRepository acesso;

    public PedidoDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    private static final String SQL_COMANDA =
            "SELECT p.a04_idpedido AS id_comanda, p.a04_idpedido AS numero_comanda, p.a04_codigomesa AS numero_mesa, c.a02_nome AS cliente_mesa, c.a02_idcliente AS id_cliente, c.a02_telefone AS telefone, c.a02_email AS email, "
          + "p.a01_idfuncionario AS id_usuario, p.a04_status AS status, p.a04_data_abertura AS data_abertura, "
          + "p.a04_data_fechamento AS data_fechamento, f.a01_nome AS usuario, "
          + "ISNULL((SELECT SUM(i.a05_valor_subtotal) FROM itempedido05 i WHERE i.a04_idpedido=p.a04_idpedido),0) AS valor_total, "
          + "(SELECT TOP 1 g.a06_forma_pagamento FROM pagamento06 g WHERE g.a04_idpedido=p.a04_idpedido ORDER BY g.a06_idpagamento DESC) AS forma_pagamento "
          + "FROM pedido04 p "
          + "JOIN funcionario01 f ON f.a01_idfuncionario=p.a01_idfuncionario "
          + "JOIN cliente02 c ON c.a02_idcliente=p.a02_idcliente";

    public List<Map<String, Object>> listar() {
        return acesso.listar(SQL_COMANDA + " ORDER BY p.a04_data_abertura DESC, p.a04_idpedido DESC");
    }

    public Map<String, Object> buscar(int id) {
        return acesso.unico(SQL_COMANDA + " WHERE p.a04_idpedido=?", id);
    }

    public int inserir(int funcionario, int cliente, String mesa) {
        return acesso.inserir("INSERT INTO pedido04(a01_idfuncionario,a02_idcliente,a04_codigomesa,a04_status,a04_tipo_pedido) VALUES (?,?,?,'ABERTA','MESA')", funcionario, cliente, mesa);
    }

    public Map<String, Object> buscarTravado(int id) {
        return acesso.unico("SELECT a04_idpedido, a04_status AS status FROM pedido04 WITH (UPDLOCK, ROWLOCK) WHERE a04_idpedido=?", id);
    }

    public int marcarProducao(int id) {
        return acesso.executar("UPDATE pedido04 SET a04_status='EM_PRODUCAO' WHERE a04_idpedido=?", id);
    }

    public int cancelar(int id) {
        return acesso.executar("UPDATE pedido04 SET a04_status='CANCELADA', a04_data_fechamento=GETDATE() WHERE a04_idpedido=?", id);
    }
}
