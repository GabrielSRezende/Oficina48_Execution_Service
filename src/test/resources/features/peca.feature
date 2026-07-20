# language: pt
Funcionalidade: Gerenciamento de Peças
  Como um administrador do sistema da Oficina48
  Eu quero gerenciar as peças automotivas do estoque

  Cenário: Cadastro de peça com sucesso
    Dado que eu tenho uma nova peça válida com o nome "Amortecedor Dianteiro", código "A100", preço 350.00 e estoque 10
    Quando eu envio uma requisição para cadastrar a peça
    Então o sistema deve salvar a peça com sucesso

  Cenário: Cadastro de peça inválida sem nome
    Dado que eu tenho uma peça inválida sem nome, código "A100", preço 350.00 e estoque 10
    Quando eu envio uma requisição para cadastrar a peça
    Então o sistema deve responder com o status HTTP 400

  Cenário: Consulta de listagem de peças
    Quando eu envio uma requisição para listar todas as peças
    Então o sistema deve retornar o status HTTP 200