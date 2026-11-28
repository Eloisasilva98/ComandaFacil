package br.com.comandafacil.dao;

import br.com.comandafacil.repository.CadastroRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Repository
public class PagamentoDAO {
    private final CadastroRepository acesso;

    public PagamentoDAO(CadastroRepository acesso) {
        this.acesso = acesso;
    }

    public List<Map<String, Object>> fechar(int id, String forma, BigDecimal desconto, BigDecimal acrescimo) {
        return acesso.listar("EXEC dbo.SP_FecharPedidoEPagar06 ?, ?, ?, ?", id, forma, desconto, acrescimo);
    }
}
