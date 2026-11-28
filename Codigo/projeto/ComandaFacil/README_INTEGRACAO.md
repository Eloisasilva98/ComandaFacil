# ComandaFacil — integração com BD_ComandaFacil (SQL Server)

## Preparação
1. Execute o script SQL original no SQL Server (banco, tabelas, view, funções, procedures e triggers).
2. Execute `AJUSTES_BANCO.sql` no mesmo banco para corrigir a procedure de fechamento e os triggers em lote.
3. Confirme que existe ao menos um funcionário ativo em `funcionario01` e produtos disponíveis em `produto03`.
4. Configure `src/main/resources/application.properties` ou variáveis de ambiente `DB_URL`, `DB_USER`, `DB_PASSWORD`. Nunca coloque credenciais reais no Git.
5. Na pasta `ComandaFacil`, execute `mvn spring-boot:run` com Java 17 e Maven instalados.
6. Acesse http://localhost:8080 e teste http://localhost:8080/api/status.

## Configuração Azure SQL
`DB_URL=jdbc:sqlserver://SEU_SERVIDOR.database.windows.net:1433;databaseName=BD_ComandaFacil;encrypt=true;trustServerCertificate=false`
Defina DB_USER e DB_PASSWORD de acordo com o usuário SQL configurado. Libere o IP do computador no firewall do Azure SQL.

## Mapeamento
- Funcionários: `funcionario01`; clientes: `cliente02`; produtos: `produto03`.
- Comandas: `pedido04`; itens: `itempedido05`; pagamentos: `pagamento06`.
- A API mantém os campos esperados pelo frontend (`id_comanda`, `numero_comanda` etc.).
- Fechamento chama `SP_FecharPedidoEPagar06` e a função `F_ObterTotalPedido01`.
- INSERT e DELETE de itens acionam triggers de estoque. UPDATE de quantidade ajusta estoque no serviço Java.

## Limitações importantes
- O banco não possui tabela própria de categorias nem campo de custo. Categorias cadastradas sem produtos ficam somente na memória do servidor e podem desaparecer após reinício; o custo é exibido como zero.
- O banco não possui tabela de autenticação/sessões ou hash de senha. O cadastro atual gera credenciais, mas não implementa login seguro. Para produção, evolua o esquema para senhas com hash e autenticação/autorização.
- O banco não guarda desconto/acréscimo em colunas separadas: o pagamento guarda o valor final. Relatórios de faturamento por itens não refletem descontos/acréscimos.
- Esta entrega não foi validada contra uma instância SQL Server real.
