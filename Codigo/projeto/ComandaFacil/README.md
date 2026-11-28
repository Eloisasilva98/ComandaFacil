# ComandaFácil — Backend Java (Spring Boot) + SQL Server

## Pré-requisitos
- JDK 17+ e Maven 3.9+
- SQL Server com o banco `BD_ComandaFacil` criado pelo seu script (tabelas, triggers e dados de exemplo)
- SQL Server com **TCP/IP habilitado** (SQL Server Configuration Manager → Protocols → TCP/IP, porta 1433) e **autenticação mista** (usuário/senha, ex.: `sa`)

## Executar (PowerShell, na pasta do pom.xml)
```powershell
$env:DB_USER="sa"
$env:DB_PASSWORD="SUA_SENHA"
mvn clean spring-boot:run
```
Instância nomeada (ex.: SQLEXPRESS):
```powershell
$env:DB_URL="jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=BD_ComandaFacil;encrypt=true;trustServerCertificate=true"
```
Depois abra **http://localhost:8080/** (não abra o HTML por duplo clique).

Testes rápidos: `/api/status`, `/api/categorias`, `/api/produtos`, `/api/usuarios`, `/api/comandas`.

## Mapeamento app → banco
| App | Banco |
|---|---|
| Comanda | `pedido04` (número da comanda = `a04_codigomesa`) |
| Cliente/mesa | `cliente02` (reaproveita pelo nome; vazio = "Consumidor") |
| Funcionário | `funcionario01` |
| Produto / estoque | `produto03` |
| Item | `itempedido05` (subtotal calculado pelo app) |
| Pagamento | `pagamento06` (gravado ao fechar) |

Estoque: o INSERT de item aciona `TRG_BaixarEstoqueItem01` e o DELETE aciona `TRG_DevolveEstoqueItem02`. O app só ajusta estoque manualmente na alteração de quantidade e no cancelamento (não há trigger de UPDATE).

## Limitações do esquema
- Não há tabela de categorias: elas vêm de `produto03.a03_categoria`. Uma categoria nova sem produtos fica só em memória até você cadastrar um produto nela.
- Não há coluna de custo: o custo aparece como 0 e o lucro estimado fica igual ao faturamento.
- Funcionário novo recebe login gerado e senha aleatória (colunas NOT NULL); o app não tem tela de login.
- O app usa o status `EM_PRODUCAO` em `pedido04`. Se criar CHECK de status, inclua esse valor.
