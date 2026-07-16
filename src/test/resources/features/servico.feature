# language: pt
Funcionalidade: Gerenciamento de Serviços
  Como um administrador do sistema da Oficina48
  Eu quero gerenciar os serviços cadastrados
  Para que eles possam ser associados às ordens de serviço

  Cenário: Cadastro de serviço com sucesso
    Dado que eu tenho um novo serviço válido com o nome "Troca de Óleo" e valor 80.00
    Quando eu envio uma requisição para cadastrar o serviço
    Então o serviço deve ser salvo com sucesso
    E o sistema deve retornar o código de status HTTP 201

  Cenário: Cadastro de serviço inválido (Sem nome)
    Dado que eu tenho um novo serviço inválido sem nome e com valor 80.00
    Quando eu envio uma requisição para cadastrar o serviço
    Então o sistema deve retornar o código de status HTTP 400

  Cenário: Consulta de serviço por ID
    Dado que existe um serviço cadastrado com o ID 1
    Quando eu envio uma requisição para buscar o serviço pelo ID 1
    Então o sistema deve retornar os dados do serviço
    E o status HTTP deve ser 200