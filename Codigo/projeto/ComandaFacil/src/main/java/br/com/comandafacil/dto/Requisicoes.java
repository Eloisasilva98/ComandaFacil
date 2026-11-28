package br.com.comandafacil.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public final class Requisicoes {
 private Requisicoes(){}
 public record Categoria(@NotBlank String nome){}
 public record Produto(@NotBlank String nome,@NotNull @DecimalMin("0.0") BigDecimal preco,@NotNull @DecimalMin("0.0") BigDecimal custo,@NotNull @Min(0) Integer quantidadeEstoque,@NotNull Integer idCategoria){}
 public record Usuario(@NotBlank String nome,String cargo,Boolean ativo){}
 public record Comanda(@NotNull @Min(1) Integer numeroMesa,Integer idCliente,@Size(max=100) String nomeCliente,@Size(max=20) String telefone,@Size(max=50) String email,@NotNull Integer idUsuario){}
 public record Item(@NotNull Integer idProduto,@NotNull @Min(1) Integer quantidade){}
 public record Quantidade(@NotNull @Min(1) Integer quantidade){}
 public record Pagamento(@NotBlank String formaPagamento){}
}
