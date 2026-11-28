CREATE DATABASE BD_ComandaFacil
GO
USE BD_ComandaFacil
GO

CREATE TABLE funcionario01 (
    a01_idfuncionario INT IDENTITY(1,1),
    a01_nome VARCHAR(100) NOT NULL,
    a01_cargo VARCHAR(50) NOT NULL DEFAULT 'Atendente',
    a01_login VARCHAR(50) NOT NULL UNIQUE,
    a01_senha VARCHAR(30) NOT NULL,
    a01_ativo BIT NOT NULL DEFAULT 1,

    PRIMARY KEY (a01_idfuncionario)
)
GO

CREATE TABLE cliente02 (
    a02_idcliente INT IDENTITY(1,1),
    a02_nome VARCHAR(100) NOT NULL,
    a02_telefone VARCHAR(20) NULL,
    a02_email VARCHAR(50) NULL,

    PRIMARY KEY (a02_idcliente)
)
GO

CREATE TABLE produto03 (
    a03_idproduto INT IDENTITY(1,1),
    a03_nome VARCHAR(70) NOT NULL,
    a03_categoria VARCHAR(50) NOT NULL,
    a03_preco DECIMAL(10,2) NOT NULL,
    a03_estoque_atual INT NOT NULL DEFAULT 0,
    a03_disponivel BIT NOT NULL DEFAULT 1,

    PRIMARY KEY (a03_idproduto)
)
GO

CREATE TABLE pedido04 (
    a04_idpedido INT IDENTITY(1,1),
    a01_idfuncionario INT NOT NULL,
    a02_idcliente INT NOT NULL, -- CLIENTE É ESSENCIAL (NOT NULL)
    a04_codigomesa VARCHAR(20) NOT NULL,
    a04_status VARCHAR(20) NOT NULL DEFAULT 'ABERTA',
    a04_tipo_pedido VARCHAR(20) NOT NULL DEFAULT 'MESA',
    a04_data_abertura DATETIME NOT NULL DEFAULT GETDATE(),
    a04_data_fechamento DATETIME NULL,

    PRIMARY KEY (a04_idpedido), 
    FOREIGN KEY (a01_idfuncionario) REFERENCES funcionario01(a01_idfuncionario),
    FOREIGN KEY (a02_idcliente) REFERENCES cliente02(a02_idcliente)   
)
GO

CREATE TABLE itempedido05 (
    a05_iditempedido INT IDENTITY(1,1),
    a04_idpedido INT NOT NULL,
    a03_idproduto INT NOT NULL,
    a05_quantidade INT NOT NULL,
    a05_preco_unitario DECIMAL(10,2) NOT NULL,
    a05_valor_subtotal DECIMAL(10,2) NOT NULL,

    PRIMARY KEY (a05_iditempedido),
    FOREIGN KEY (a04_idpedido) REFERENCES pedido04(a04_idpedido),
    FOREIGN KEY (a03_idproduto) REFERENCES produto03(a03_idproduto)
)
GO

CREATE TABLE pagamento06 (
    a06_idpagamento INT IDENTITY(1,1),
    a04_idpedido INT NOT NULL,
    a06_forma_pagamento VARCHAR(20) NOT NULL,
    a06_valor DECIMAL(10,2) NOT NULL,
    a06_data_pagamento DATETIME NOT NULL DEFAULT GETDATE(),
    
    PRIMARY KEY (a06_idpagamento),
    FOREIGN KEY (a04_idpedido) REFERENCES pedido04(a04_idpedido)
)

SELECT * FROM funcionario01
SELECT * FROM cliente02
SELECT * FROM produto03
SELECT * FROM pedido04
SELECT * FROM itempedido05
SELECT * FROM pagamento06

-- 1 VIEW PARA VISUALIZAR O VALOR TOTAL
GO
CREATE OR ALTER VIEW VW_PedidoTotal AS
SELECT p.a04_idpedido,p.a04_codigomesa,p.a04_status,p.a04_tipo_pedido,p.a04_data_abertura,
    p.a04_data_fechamento, f.a01_nome AS funcionario_nome,c.a02_nome AS cliente_nome,
    ISNULL(SUM(i.a05_valor_subtotal), 0.00) AS a04_valor_total
FROM pedido04 p
INNER JOIN funcionario01 f 
ON p.a01_idfuncionario = f.a01_idfuncionario
INNER JOIN cliente02 c 
ON p.a02_idcliente = c.a02_idcliente
LEFT JOIN itempedido05 i 
ON p.a04_idpedido = i.a04_idpedido
GROUP BY p.a04_idpedido,p.a04_codigomesa,p.a04_status,p.a04_tipo_pedido,p.a04_data_abertura,
p.a04_data_fechamento,f.a01_nome,c.a02_nome;


SELECT * FROM VW_PedidoTotal


-- 1. TRIGGER: BAIXA DE ESTOQUE AO INSERIR ITEM

GO
CREATE OR ALTER TRIGGER TRG_BaixarEstoqueItem01
ON itempedido05
AFTER INSERT
AS
BEGIN
    UPDATE p
    SET p.a03_estoque_atual = p.a03_estoque_atual - i.a05_quantidade
    FROM produto03 p
    INNER JOIN inserted i ON p.a03_idproduto = i.a03_idproduto;
END

-- 2. TRIGGER: DEVOLUÇÃO DE ESTOQUE AO EXCLUIR ITEM CANCELADO

GO
CREATE OR ALTER TRIGGER TRG_DevolveEstoqueItem02
ON itempedido05
AFTER DELETE
AS
BEGIN
    UPDATE p
    SET p.a03_estoque_atual = p.a03_estoque_atual + d.a05_quantidade
    FROM produto03 p
    INNER JOIN deleted d ON p.a03_idproduto = d.a03_idproduto;
END


-- STORED PROCEDURES DO SISTEMA 

-- 1. INSERIR FUNCIONÁRIO

GO
CREATE OR ALTER PROCEDURE SP_AdicionarFuncionario01 (@nome VARCHAR(100),@login VARCHAR(50),
    @senha VARCHAR(30),@cargo VARCHAR(50) = 'Atendente',@ativo BIT = 1)
AS
BEGIN
    INSERT INTO funcionario01 (a01_nome, a01_cargo, a01_login, a01_senha, a01_ativo)
    VALUES (@nome, @cargo, @login, @senha, @ativo);

    SELECT SCOPE_IDENTITY() AS a01_idfuncionario;
END

EXEC SP_AdicionarFuncionario01 @nome = 'Carlos Gerente', @login = 'carlos.g', @senha = '123', @cargo = 'Gerente'


-- 2. INSERIR CLIENTE

GO
CREATE OR ALTER PROCEDURE SP_InserirCliente02 (@nome VARCHAR(100),
@telefone VARCHAR(20) = NULL,@email VARCHAR(50) = NULL)
AS
BEGIN
    INSERT INTO cliente02 (a02_nome, a02_telefone, a02_email)
    VALUES (@nome, @telefone, @email);

    SELECT SCOPE_IDENTITY() AS a02_idcliente;
END


EXEC SP_InserirCliente02 @nome = 'João Silva', @telefone = '(11) 98888-7777', @email = 'joao@email.com';

-- 3. INSERIR PRODUTO

GO
CREATE OR ALTER PROCEDURE SP_InserirProduto03 (@nome VARCHAR(70), @categoria VARCHAR(50),
    @preco DECIMAL(10,2),@estoque_atual INT = 0,@disponivel BIT = 1)
AS 
BEGIN
    INSERT INTO produto03 (a03_nome, a03_categoria, a03_preco, a03_estoque_atual, a03_disponivel)
    VALUES (@nome, @categoria, @preco, @estoque_atual, @disponivel);

    SELECT SCOPE_IDENTITY() AS a03_idproduto;
END

EXEC SP_InserirProduto03 @nome = 'Hambúrguer Gourmet', @categoria = 'Lanches', @preco = 30.00, @estoque_atual = 50
EXEC SP_InserirProduto03 @nome = 'Refrigerante 350ml', @categoria = 'Bebidas', @preco = 6.00, @estoque_atual = 100

-- 4. INSERIR PEDIDO / ABRIR COMANDA (Cliente Obrigatório)

GO
CREATE OR ALTER PROCEDURE SP_InserirPedido04 (@idfuncionario INT,@idcliente INT, 
    @codigomesa VARCHAR(20),@status VARCHAR(20) = 'ABERTA',@tipo_pedido VARCHAR(20) = 'MESA',
    @data_abertura DATETIME = NULL,@data_fechamento DATETIME = NULL)
AS
BEGIN
    IF @data_abertura IS NULL
    SET @data_abertura = GETDATE();
    INSERT INTO pedido04 (a01_idfuncionario, a02_idcliente, a04_codigomesa, a04_status, 
    a04_tipo_pedido, a04_data_abertura, a04_data_fechamento) 
    VALUES (@idfuncionario,@idcliente,@codigomesa,@status, @tipo_pedido,@data_abertura, @data_fechamento)

    SELECT SCOPE_IDENTITY() AS a04_idpedido;
END

EXEC SP_InserirPedido04 @idfuncionario = 1, @idcliente = 1, @codigomesa = 'Mesa 01'

-- 5. ADICIONAR ITEM AO PEDIDO (Busca preço unitário e calcula subtotal automaticamente)

GO
CREATE OR ALTER PROCEDURE SP_AdicionarItemPedido05 (@idpedido INT,@idproduto INT,@quantidade INT)
AS
BEGIN
    DECLARE @preco_unitario DECIMAL(10,2);
    DECLARE @subtotal DECIMAL(10,2);

    SELECT @preco_unitario = a03_preco FROM produto03 WHERE a03_idproduto = @idproduto;
    SET @subtotal = @preco_unitario * @quantidade;

    INSERT INTO itempedido05 (a04_idpedido, a03_idproduto, a05_quantidade, a05_preco_unitario, a05_valor_subtotal)
    VALUES (@idpedido, @idproduto, @quantidade, @preco_unitario, @subtotal);

    SELECT SCOPE_IDENTITY() AS a05_iditempedido;
END

EXEC SP_AdicionarItemPedido05 @idpedido = 1, @idproduto = 1, @quantidade = 2 
EXEC SP_AdicionarItemPedido05 @idpedido = 1, @idproduto = 2, @quantidade = 1 

-- 1. ESCALAR FUNCTION PARA CALCULAR O TOTAL DE UM PEDIDO ESPECÍFICO

GO
CREATE OR ALTER FUNCTION F_ObterTotalPedido01 (@idpedido INT)
RETURNS DECIMAL(10,2)
AS
BEGIN
    DECLARE @total DECIMAL(10,2);
    
    SELECT @total = ISNULL(SUM(a05_valor_subtotal), 0.00)
    FROM itempedido05
    WHERE a04_idpedido = @idpedido;

    RETURN @total
END

SELECT dbo.F_ObterTotalPedido01(1) 'Total Calculado da Função'


-- 6. FECHAR PEDIDO E REGISTRAR PAGAMENTO COM TRANSAÇÃO, DESCONTO OU ACRÉSCIMO
GO
CREATE OR ALTER PROCEDURE SP_FecharPedidoEPagar06 (
    @idpedido INT,
    @forma_pagamento VARCHAR(20),
    @percentual_desconto DECIMAL(5,2) = 0.00, -- Ex: 10.00 para 10% de desconto
    @valor_acrescimo DECIMAL(10,2) = 0.00     -- Ex: 5.00 para taxa de entrega ou couvert
)
AS
BEGIN
    BEGIN TRANSACTION;
    BEGIN TRY
        DECLARE @valor_bruto DECIMAL(10,2);
        DECLARE @valor_final DECIMAL(10,2);

        SET @valor_bruto = dbo.F_ObterTotalPedido01(@idpedido);

        IF @valor_bruto = 0
        BEGIN
            RAISERROR('Não é possível fechar um pedido sem itens.', 16, 1);
            ROLLBACK TRANSACTION;
            RETURN
        END

        SET @valor_final = (@valor_bruto * (1 - (@percentual_desconto / 100.00))) + @valor_acrescimo;

        INSERT INTO pagamento06 (a04_idpedido, a06_forma_pagamento, a06_valor, a06_data_pagamento)
        VALUES (@idpedido, @forma_pagamento, @valor_final, GETDATE());

        UPDATE pedido04
        SET a04_status = 'FECHADA',
            a04_data_fechamento = GETDATE()
        WHERE a04_idpedido = @idpedido;

        COMMIT TRANSACTION;
        
        SELECT @idpedido AS a04_idpedido, @valor_final AS valor_pago, 'Pedido fechado com sucesso!' AS mensagem;
    END TRY
    BEGIN CATCH
        ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END


EXEC SP_FecharPedidoEPagar06 @idpedido = 1, @forma_pagamento = 'PIX', @percentual_desconto = 10.00


-- Validação Final de Totais e Estoque
SELECT * FROM VW_PedidoTotal
SELECT * FROM produto03 

