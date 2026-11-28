# Numeração automática e mesas

O número da comanda agora é o ID gerado pelo banco (a04_idpedido). O número da mesa é armazenado no campo existente a04_codigomesa. Não há alteração de estrutura SQL. Comandas antigas passam a mostrar o antigo código como mesa.

Abra duas comandas para a mesma mesa e confira IDs distintos. Execute mvn clean spring-boot:run e atualize o navegador com Ctrl+F5.

O problema de estoque ainda está em investigação; nenhuma lógica de estoque foi alterada nesta versão.
