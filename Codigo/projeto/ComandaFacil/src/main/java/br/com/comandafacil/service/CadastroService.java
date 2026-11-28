package br.com.comandafacil.service;

import br.com.comandafacil.dto.Requisicoes;
import br.com.comandafacil.exception.RegraNegocioException;
import br.com.comandafacil.dao.ProdutoDAO;
import br.com.comandafacil.dao.FuncionarioDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

@Service
public class CadastroService {
    private final ProdutoDAO produtoDAO;
    private final FuncionarioDAO funcionarioDAO;

    // O banco nao tem tabela de categorias (a03_categoria e um VARCHAR em produto03).
    // Categorias novas ficam aqui ate existir um produto usando-as; a partir dai vivem no banco.
    private final Set<String> categoriasExtras = new ConcurrentSkipListSet<>(String.CASE_INSENSITIVE_ORDER);

    public CadastroService(ProdutoDAO produtoDAO, FuncionarioDAO funcionarioDAO) {
        this.produtoDAO = produtoDAO;
        this.funcionarioDAO = funcionarioDAO;
    }

    // ---------------- Categorias ----------------
    private synchronized List<String> nomesCategorias() {
        TreeSet<String> s = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Map<String, Object> m : produtoDAO.listarCategorias()) s.add(String.valueOf(m.get("nome")));
        s.addAll(categoriasExtras);
        return new ArrayList<>(s);
    }

    public List<Map<String, Object>> categorias() {
        List<String> nomes = nomesCategorias();
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < nomes.size(); i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id_categoria", i + 1);
            m.put("nome", nomes.get(i));
            out.add(m);
        }
        return out;
    }

    public int criarCategoria(Requisicoes.Categoria c) {
        String nome = c.nome().trim();
        if (nome.length() > 50) throw new RegraNegocioException("Categoria deve ter no máximo 50 caracteres");
        categoriasExtras.add(nome);
        List<String> nomes = nomesCategorias();
        for (int i = 0; i < nomes.size(); i++) if (nomes.get(i).equalsIgnoreCase(nome)) return i + 1;
        return nomes.size();
    }

    private String nomeCategoria(int id) {
        List<String> nomes = nomesCategorias();
        if (id < 1 || id > nomes.size()) throw new RegraNegocioException("Categoria não encontrada");
        return nomes.get(id - 1);
    }

    // ---------------- Produtos ----------------
    public List<Map<String, Object>> produtos() {
        // O banco nao tem coluna de custo: devolvemos 0 para manter o contrato com o frontend.
        return produtoDAO.listar();
    }

    public int criarProduto(Requisicoes.Produto p) {
        validarProduto(p);
        return produtoDAO.inserir(p.nome().trim(), nomeCategoria(p.idCategoria()), p.preco(), p.quantidadeEstoque());
    }

    public void editarProduto(int id, Requisicoes.Produto p) {
        validarProduto(p);
        verificar(produtoDAO.editar(p.nome().trim(), p.preco(), nomeCategoria(p.idCategoria()), id));
    }

    @Transactional
    public void entradaEstoque(int id, int quantidade) {
        if (quantidade <= 0) throw new RegraNegocioException("Quantidade inválida");
        verificar(produtoDAO.adicionarEstoque(quantidade, id));
    }

    private void validarProduto(Requisicoes.Produto p) {
        if (p.nome().trim().length() > 70) throw new RegraNegocioException("Nome do produto deve ter no máximo 70 caracteres");
    }

    // ---------------- Funcionarios ----------------
    public List<Map<String, Object>> usuarios() {
        return funcionarioDAO.listar();
    }

    public int criarUsuario(Requisicoes.Usuario u) {
        validarUsuario(u);
        // O frontend nao tem login/senha: gera login unico e senha aleatoria (colunas NOT NULL no banco).
        String senha = UUID.randomUUID().toString().substring(0, 8);
        return funcionarioDAO.inserir(u.nome().trim(), cargo(u), gerarLogin(u.nome()), senha, u.ativo() == null ? Boolean.TRUE : u.ativo());
    }

    public void alterarUsuario(int id, Requisicoes.Usuario u) {
        validarUsuario(u);
        verificar(funcionarioDAO.editar(u.nome().trim(), cargo(u), u.ativo() == null ? Boolean.TRUE : u.ativo(), id));
    }

    private String cargo(Requisicoes.Usuario u) {
        return (u.cargo() == null || u.cargo().isBlank()) ? "Atendente" : u.cargo().trim();
    }

    private void validarUsuario(Requisicoes.Usuario u) {
        if (u.nome().trim().length() > 100) throw new RegraNegocioException("Nome deve ter no máximo 100 caracteres");
        if (cargo(u).length() > 50) throw new RegraNegocioException("Cargo deve ter no máximo 50 caracteres");
    }

    private String gerarLogin(String nome) {
        String base = Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase()
                .replaceAll("[^a-z0-9]+", ".").replaceAll("^\\.|\\.$", "");
        if (base.isEmpty()) base = "usuario";
        if (base.length() > 40) base = base.substring(0, 40);
        String login = base;
        int n = 1;
        while (funcionarioDAO.buscarLogin(login) != null) login = base + "." + (++n);
        return login;
    }

    private void verificar(int n) {
        if (n == 0) throw new RegraNegocioException("Registro não encontrado");
    }
}
