package br.com.comandafacil.controller;
import br.com.comandafacil.service.CadastroService;
import br.com.comandafacil.dto.Requisicoes;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") public class CadastroController {
 private final CadastroService s; public CadastroController(CadastroService s){this.s=s;}
 @GetMapping("/categorias") public Object categorias(){return s.categorias();}
 @PostMapping("/categorias") public Object categoria(@Valid @RequestBody Requisicoes.Categoria p){return Map.of("id_categoria",s.criarCategoria(p));}
 @GetMapping("/produtos") public Object produtos(){return s.produtos();}
 @PostMapping("/produtos") public Object produto(@Valid @RequestBody Requisicoes.Produto p){return Map.of("id_produto",s.criarProduto(p));}
 @PutMapping("/produtos/{id}") public void editar(@PathVariable int id,@Valid @RequestBody Requisicoes.Produto p){s.editarProduto(id,p);}
 @PostMapping("/produtos/{id}/estoque") public void estoque(@PathVariable int id,@Valid @RequestBody Requisicoes.Quantidade p){s.entradaEstoque(id,p.quantidade());}
 @GetMapping("/usuarios") public Object usuarios(){return s.usuarios();}
 @PostMapping("/usuarios") public Object usuario(@Valid @RequestBody Requisicoes.Usuario p){return Map.of("id_usuario",s.criarUsuario(p));}
 @PutMapping("/usuarios/{id}") public void usuario(@PathVariable int id,@Valid @RequestBody Requisicoes.Usuario p){s.alterarUsuario(id,p);}
}
