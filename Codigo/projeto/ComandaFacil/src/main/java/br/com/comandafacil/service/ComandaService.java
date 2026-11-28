package br.com.comandafacil.service;

import br.com.comandafacil.dto.Requisicoes;
import br.com.comandafacil.exception.RegraNegocioException;
import br.com.comandafacil.dao.PedidoDAO;
import br.com.comandafacil.dao.ItemPedidoDAO;
import br.com.comandafacil.dao.FuncionarioDAO;
import br.com.comandafacil.dao.ClienteDAO;
import br.com.comandafacil.dao.ProdutoDAO;
import br.com.comandafacil.dao.PagamentoDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Mapeamento comanda -> pedido04, item -> itempedido05, pagamento -> pagamento06.
 * Triggers do banco: INSERT em itempedido05 baixa o estoque e DELETE devolve.
 * Nao existe trigger de UPDATE, entao a alteracao de quantidade e o cancelamento ajustam o estoque aqui.
 */
@Service
public class ComandaService {
    private final PedidoDAO pedidoDAO;
    private final ItemPedidoDAO itemPedidoDAO;
    private final FuncionarioDAO funcionarioDAO;
    private final ClienteDAO clienteDAO;
    private final ProdutoDAO produtoDAO;
    private final PagamentoDAO pagamentoDAO;

    public ComandaService(PedidoDAO pedidoDAO, ItemPedidoDAO itemPedidoDAO, FuncionarioDAO funcionarioDAO, ClienteDAO clienteDAO, ProdutoDAO produtoDAO, PagamentoDAO pagamentoDAO) {
        this.pedidoDAO = pedidoDAO;
        this.itemPedidoDAO = itemPedidoDAO;
        this.funcionarioDAO = funcionarioDAO;
        this.clienteDAO = clienteDAO;
        this.produtoDAO = produtoDAO;
        this.pagamentoDAO = pagamentoDAO;
    }


    public List<Map<String, Object>> listar() {
        return pedidoDAO.listar();
    }

    public Map<String, Object> detalhe(int id) {
        Map<String, Object> c = pedidoDAO.buscar(id);
        if (c == null) throw new RegraNegocioException("Comanda não encontrada");
        c.put("itens", itemPedidoDAO.listar(id));
        return c;
    }

    @Transactional
    public int abrir(Requisicoes.Comanda c) {
        if (funcionarioDAO.buscarAtivo(c.idUsuario()) == null)
            throw new RegraNegocioException("Funcionário inexistente ou inativo");
        String codigo = String.valueOf(c.numeroMesa());
        int idCliente = cliente(c);
        return pedidoDAO.inserir(c.idUsuario(), idCliente, codigo);
    }

    public List<Map<String, Object>> clientes() {
        return clienteDAO.listar();
    }

    private int cliente(Requisicoes.Comanda c) {
        if (c.idCliente() != null) {
            if (clienteDAO.buscar(c.idCliente()) == null)
                throw new RegraNegocioException("Cliente não encontrado");
            return c.idCliente();
        }
        if (c.nomeCliente() == null || c.nomeCliente().isBlank())
            throw new RegraNegocioException("Informe o nome do novo cliente");
        return clienteDAO.inserir(c.nomeCliente().trim(), vazio(c.telefone()), vazio(c.email()));
    }

    private String vazio(String s) { return s == null || s.isBlank() ? null : s.trim(); }

    private Map<String, Object> pedidoTravado(int id) {
        Map<String, Object> c = pedidoDAO.buscarTravado(id);
        if (c == null) throw new RegraNegocioException("Comanda não encontrada");
        return c;
    }

    private void aberta(int id) {
        if (!"ABERTA".equals(pedidoTravado(id).get("status"))) throw new RegraNegocioException("A comanda precisa estar ABERTA");
    }

    private void ativa(int id) {
        Object s = pedidoTravado(id).get("status");
        if (!("ABERTA".equals(s) || "EM_PRODUCAO".equals(s))) throw new RegraNegocioException("Comanda não está ativa");
    }

    private Map<String, Object> produto(int id) {
        Map<String, Object> p = produtoDAO.buscarTravado(id);
        if (p == null) throw new RegraNegocioException("Produto não encontrado");
        return p;
    }

    private void exigirEstoque(Map<String, Object> p, int qtd) {
        if (((Number) p.get("estoque")).intValue() < qtd) throw new RegraNegocioException("Estoque insuficiente");
    }

    @Transactional
    public void adicionar(int id, Requisicoes.Item i) {
        aberta(id);
        Map<String, Object> p = produto(i.idProduto());
        if (((Number) p.get("disponivel")).intValue() != 1) throw new RegraNegocioException("Produto indisponível");
        exigirEstoque(p, i.quantidade());
        Map<String, Object> existente = itemPedidoDAO.buscarProduto(id, i.idProduto());
        if (existente != null) {
            alterarQuantidade(id, ((Number) existente.get("id_item")).intValue(), ((Number) existente.get("quantidade")).intValue() + i.quantidade());
            return;
        }
        BigDecimal preco = new BigDecimal(p.get("preco").toString());
        BigDecimal subtotal = preco.multiply(BigDecimal.valueOf(i.quantidade()));
        // A trigger TRG_BaixarEstoqueItem01 baixa o estoque neste INSERT.
        itemPedidoDAO.inserir(id, i.idProduto(), i.quantidade(), preco, subtotal);
    }

    @Transactional
    public void alterarQuantidade(int id, int itemId, int quantidade) {
        aberta(id);
        if (quantidade < 1) throw new RegraNegocioException("Quantidade inválida");
        Map<String, Object> i = itemPedidoDAO.buscarTravado(itemId, id);
        if (i == null) throw new RegraNegocioException("Item não encontrado");
        int dif = quantidade - ((Number) i.get("quantidade")).intValue();
        int pid = ((Number) i.get("id_produto")).intValue();
        Map<String, Object> p = produto(pid);
        if (dif > 0) {
            if (((Number) p.get("disponivel")).intValue() != 1) throw new RegraNegocioException("Produto indisponível");
            exigirEstoque(p, dif);
        }
        // Nao ha trigger de UPDATE: ajusta item, subtotal e estoque manualmente.
        itemPedidoDAO.alterarQuantidade(quantidade, quantidade, itemId, id);
        produtoDAO.subtrairEstoque(dif, pid);
    }

    @Transactional
    public void remover(int id, int itemId) {
        aberta(id);
        Map<String, Object> i = itemPedidoDAO.buscarParaRemover(itemId, id);
        if (i == null) throw new RegraNegocioException("Item não encontrado");
        // A trigger TRG_DevolveEstoqueItem02 devolve o estoque neste DELETE (nao devolver de novo aqui).
        itemPedidoDAO.remover(itemId, id);
    }

    @Transactional
    public void producao(int id) {
        aberta(id);
        if (itemPedidoDAO.buscarPrimeiro(id) == null) throw new RegraNegocioException("Comanda sem itens");
        pedidoDAO.marcarProducao(id);
    }

    @Transactional
    public void fechar(int id, String forma) {
        ativa(id);
        if (forma == null || forma.isBlank()) throw new RegraNegocioException("Informe a forma de pagamento");
        if (forma.trim().length() > 20) throw new RegraNegocioException("Forma de pagamento deve ter no máximo 20 caracteres");
        // Usa a procedure do banco, que calcula o total e registra o pagamento em transacao.
        pagamentoDAO.fechar(id, forma.trim(), BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Transactional
    public void cancelar(int id) {
        ativa(id);
        List<Map<String, Object>> itens = itemPedidoDAO.agruparQuantidades(id);
        for (Map<String, Object> i : itens) {
            int pid = ((Number) i.get("id_produto")).intValue();
            produto(pid);
            produtoDAO.adicionarEstoque(((Number) i.get("quantidade")).intValue(), pid);
        }
        pedidoDAO.cancelar(id);
    }
}
