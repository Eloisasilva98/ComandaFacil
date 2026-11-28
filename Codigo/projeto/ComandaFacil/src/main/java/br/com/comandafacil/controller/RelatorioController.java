package br.com.comandafacil.controller;

import br.com.comandafacil.dao.RelatorioDAO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {
    private final RelatorioDAO relatorioDAO;

    public RelatorioController(RelatorioDAO relatorioDAO) {
        this.relatorioDAO = relatorioDAO;
    }

    @GetMapping("/resumo")
    public Object resumo() {
        return relatorioDAO.resumo();
    }

    @GetMapping("/produtos-mais-vendidos")
    public Object ranking() {
        return relatorioDAO.ranking();
    }

    @GetMapping("/vendas-diarias")
    public Object vendas() {
        return relatorioDAO.vendas();
    }
}
