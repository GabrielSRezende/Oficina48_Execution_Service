# language: pt
Funcionalidade: Gerenciamento de Insumos
  Como um administrador do sistema da Oficina48
  Eu quero gerenciar os insumos da oficina

  Cenário: Cadastro de insumo inválido sem nome
    Dado que eu tenho um insumo inválido sem nome, unidade "Litro", preço 45.00 e estoque 15.0
    Quando eu envio uma requisição para cadastrar o insumo
    Então o sistema deve processar a consulta com sucesso

  Cenário: Cadastro de insumo inválido sem nome
    Dado que eu tenho um insumo inválido sem nome, unidade "Litro", preço 45.00 e estoque 15.0
    Quando eu envio uma requisição para cadastrar o insumo
    Então o sistema deve responder com o status HTTP 400

  Cenário: Consulta de insumo por ID
    Quando eu envio uma requisição para buscar o insumo pelo ID 1
    Então o sistema deve processar a consulta com sucesso

