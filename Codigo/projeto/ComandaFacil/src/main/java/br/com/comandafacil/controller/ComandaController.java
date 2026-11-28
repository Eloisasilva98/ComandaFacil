package br.com.comandafacil.controller;
import br.com.comandafacil.service.ComandaService;
import br.com.comandafacil.dto.Requisicoes;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/comandas") public class ComandaController {
 private final ComandaService s;public ComandaController(ComandaService s){this.s=s;}
 @GetMapping("/clientes") public Object clientes(){return s.clientes();}
 @GetMapping public Object listar(){return s.listar();}
 @GetMapping("/{id}") public Object detalhe(@PathVariable int id){return s.detalhe(id);}
 @PostMapping public Object abrir(@Valid @RequestBody Requisicoes.Comanda p){return Map.of("id_comanda",s.abrir(p));}
 @PostMapping("/{id}/itens") public void adicionar(@PathVariable int id,@Valid @RequestBody Requisicoes.Item p){s.adicionar(id,p);}
 @PutMapping("/{id}/itens/{itemId}") public void alterar(@PathVariable int id,@PathVariable int itemId,@Valid @RequestBody Requisicoes.Quantidade p){s.alterarQuantidade(id,itemId,p.quantidade());}
 @DeleteMapping("/{id}/itens/{itemId}") public void remover(@PathVariable int id,@PathVariable int itemId){s.remover(id,itemId);}
 @PostMapping("/{id}/producao") public void producao(@PathVariable int id){s.producao(id);}
 @PostMapping("/{id}/fechar") public void fechar(@PathVariable int id,@Valid @RequestBody Requisicoes.Pagamento p){s.fechar(id,p.formaPagamento());}
 @PostMapping("/{id}/cancelar") public void cancelar(@PathVariable int id){s.cancelar(id);}
}
