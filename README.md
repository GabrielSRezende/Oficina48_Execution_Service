# Oficina48_Execution_Service
Projeto Pós-Tech Fase 04 - Microserviço Execution

Este microsserviço é responsável pela gestão do catálogo de insumos, peças e serviços da oficina, e pela orquestração dos fluxos de **diagnóstico** e **execução** de uma Ordem de Serviço, comunicando-se de forma assíncrona com o `OS SERVICE` via AWS SQS.

---

## 🐳 Rodando localmente

Este serviço faz parte do ecossistema **Oficina48**, composto por múltiplos microsserviços (OS Service, Billing Service, Execution Service) que se comunicam via SQS (LocalStack) e compartilham a mesma infraestrutura de containers.

Para rodar este serviço **junto com os demais**, utilize o `docker-compose.yml` centralizado no repositório [`Oficina48_InfraKubernetes`](../Oficina48_InfraKubernetes):

```bash
cd ../Oficina48_InfraKubernetes
docker compose up --build
```

> ⚠️ **Não existe um `docker-compose.yml` de execução isolada neste repositório.** O compose do `Oficina48_InfraKubernetes` espera que este repositório esteja clonado como uma pasta irmã (`../Oficina48_OS_Service`, `../Oficina48_Billing_Service`, `../Oficina48_Execution_Service`), pois o `build.context` de cada serviço referencia esse caminho relativo.

**Estrutura de pastas esperada:**
```
Projetos/
├── Oficina48_InfraKubernetes/   ← contém o docker-compose.yml
├── Oficina48_OS_Service/
├── Oficina48_Billing_Service/
└── Oficina48_Execution_Service/
```

Após subir, este serviço estará disponível em `http://localhost:<PORTA>`.

---

## 📋 Referência das Filas SQS

O microsserviço utiliza as seguintes filas SQS para a integração de eventos:

| Nome da Fila | Direção | Evento Correspondente | Descrição |
| :--- | :--- | :--- | :--- |
| `diagnostico-solicitado` | **Entrada** (Consumer) | `DiagnosticoSolicitadoEvent` | Recebe a solicitação para iniciar o diagnóstico de uma Ordem de Serviço (OS Service). |
| `execucao-solicitada` | **Entrada** (Consumer) | `ExecucaoSolicitadaEvent` | Recebe a solicitação para iniciar a execução de uma Ordem de Serviço já orçada/aprovada. |
| `orcamento-reprovado-execution` | **Entrada** (Consumer) | `OrcamentoReprovadoEvent` | Notifica que o orçamento foi reprovado pelo cliente, cancelando a Ordem de Serviço. |
| `diagnostico-finalizado` | **Saída** (Producer) | `DiagnosticoFinalizadoEvent` | Notifica que o diagnóstico foi concluído, contendo os insumos, peças e serviços identificados. |
| `execucao-finalizada` | **Saída** (Producer) | `ExecucaoFinalizadaEvent` | Notifica que a execução da Ordem de Serviço foi concluída com sucesso. |
| `falha-execution-service` | **Saída** (Producer) | `ComunicarFalhaEvent` | Notifica que ocorreu uma falha durante o diagnóstico ou a execução (ver motivos abaixo). |

### Motivos de Falha (`MotivoErro`)

| Motivo | Descrição |
| :--- | :--- |
| `ORDEM_SERVICO_NAO_ENCONTRADA` | A ordem de serviço não foi encontrada. |
| `SAGA_INVALIDA_OU_OBSOLETA` | A transação da Saga está inválida ou expirou. |
| `EQUIPAMENTO_DIAGNOSTICO_OFFLINE` | O scanner de diagnóstico não respondeu a tempo. |
| `EXECUCAO_FALHOU_CONEXAO_REDE` | Falha de comunicação entre os microsserviços OSS e ES. |
| `STATUS_INVALIDO_PARA_OPERACAO` | A ordem de serviço não está no status correto para esta ação. |
| `DIAGNOSTICO_REJEITADO_PELO_CLIENTE` | Cliente rejeitou o diagnóstico. |
| `INSUMOS_INSUFICIENTES` | Os insumos para esse serviço são insuficientes. |

---

## 🛠️ Guia de Testes do Fluxo de Mensageria Local

Este guia descreve os passos e comandos necessários para testar localmente o ciclo de diagnóstico/execução e a comunicação do microsserviço utilizando o **LocalStack** para simular as filas SQS.

### Pré-requisitos
* Docker e Docker Compose instalados e rodando.
* AWS CLI configurado ou `awslocal` instalado.

---

### 1. Inicializar os Containers
Suba o banco de dados MongoDB e o simulador LocalStack:
```bash
docker compose up -d
```

### 2. Simular Solicitação de Diagnóstico (Fila de Entrada)
Envie o evento de solicitação de diagnóstico para a fila `diagnostico-solicitado` para que o serviço registre o início do diagnóstico da Ordem de Serviço:

```bash
docker exec -it oficina48-localstack awslocal sqs send-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/diagnostico-solicitado \
  --message-body '{
    "sagaId": "saga-12345",
    "occurredAt": "2026-07-16T10:00:00.000000",
    "ordemServicoId": 12345,
    "veiculoId": 987
  }'
```

### 3. Finalizar o Diagnóstico (Endpoint REST)
Com a Ordem de Serviço em diagnóstico, finalize-a informando os insumos, peças e serviços identificados:

```bash
curl -X POST http://localhost:8082/api/diagnosticos/12345/finalizar \
  -H "Content-Type: application/json" \
  -d '{
    "insumos": [
      { "id": "1", "nome": "Fluido de Freio DOT4", "preco": 45.00, "quantidade": 2 }
    ],
    "pecas": [
      { "id": "2", "nome": "Pastilha de Freio Dianteira", "preco": 120.00, "quantidade": 1 }
    ],
    "servicos": [
      { "id": "3", "nome": "Troca de Pastilhas", "preco": 80.00, "quantidade": 1 }
    ]
  }'
```

### 4. Obter a Notificação de Diagnóstico Finalizado (Fila de Resposta)
Consuma a mensagem da fila `diagnostico-finalizado` para confirmar o envio do orçamento ao `OS SERVICE`:

```bash
docker exec -it oficina48-localstack awslocal sqs receive-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/diagnostico-finalizado
```
> 💡 **Nota:** O corpo da mensagem conterá o `status` da Ordem de Serviço e as listas de `insumos`, `pecas` e `servicos` identificadas no diagnóstico.

---

### 5. Simular Aprovação e Solicitação de Execução (Fila de Entrada)
Após a aprovação do orçamento pelo cliente (fluxo tratado no `BILLING SERVICE`), simule a solicitação de execução:

```bash
docker exec -it oficina48-localstack awslocal sqs send-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/execucao-solicitada \
  --message-body '{
    "sagaId": "saga-12345",
    "occurredAt": "2026-07-16T11:00:00.000000",
    "ordemServicoId": 12345
  }'
```

### 6. Finalizar a Execução (Endpoint REST)
Com a Ordem de Serviço em execução, finalize o serviço mecânico:

```bash
curl -X POST http://localhost:8082/api/execucoes/12345/finalizar
```

### 7. Obter a Notificação de Execução Finalizada (Fila de Resposta)
Consuma a mensagem da fila `execucao-finalizada` para confirmar que o `OS SERVICE` foi notificado:

```bash
docker exec -it oficina48-localstack awslocal sqs receive-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/execucao-finalizada
```

---

### 8. Simular Reprovação de Orçamento (Fluxo de Cancelamento)
Para simular o cancelamento de uma Ordem de Serviço por reprovação do orçamento, envie o evento na fila `orcamento-reprovado-execution`:

```bash
docker exec -it oficina48-localstack awslocal sqs send-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/orcamento-reprovado-execution \
  --message-body '{
    "ordemServicoId": 12345,
    "sagaId": "saga-12345"
  }'
```

### 9. Simular Comunicação de Falha (Endpoint REST)
Para simular uma falha manual durante o diagnóstico (ex: equipamento offline), utilize o endpoint de comunicação de erro:

```bash
curl -X POST http://localhost:8082/api/diagnosticos/12345/comunicar-falha \
  -H "Content-Type: application/json" \
  -d '{
    "motivoErro": "EQUIPAMENTO_DIAGNOSTICO_OFFLINE"
  }'
```

Em seguida, consuma a fila de falhas para confirmar o disparo do evento:

```bash
docker exec -it oficina48-localstack awslocal sqs receive-message \
  --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/falha-execution-service
```

---

### 🧹 Limpeza de Filas (Purge)
Para limpar as mensagens e reiniciar os cenários de testes locais sem interferência, execute:

```bash
# Limpar diagnósticos solicitados
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/diagnostico-solicitado

# Limpar execuções solicitadas
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/execucao-solicitada

# Limpar diagnósticos finalizados
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/diagnostico-finalizado

# Limpar execuções finalizadas
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/execucao-finalizada

# Limpar falhas
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/falha-execution-service

# Limpar reprovações de orçamento
docker exec -it oficina48-localstack awslocal sqs purge-queue --queue-url http://sqs.us-east-1.localhost.localstack.cloud:4566/000000000000/orcamento-reprovado-execution
```

---

## 📚 Catálogo de Insumos, Peças e Serviços

Além da orquestração da Saga, o **EXECUTION SERVICE** expõe endpoints REST para o gerenciamento (CRUD) do catálogo utilizado nos diagnósticos:

| Recurso | Endpoint Base | Descrição |
| :--- | :--- | :--- |
| Insumos | `/api/insumos` | Materiais de consumo (óleo, fluidos, etc.), com controle de estoque em litros/unidades fracionárias. |
| Peças | `/api/pecas` | Peças de reposição, identificadas por código de fabricante, com controle de estoque em unidades inteiras. |
| Serviços | `/api/servicos` | Mão de obra e serviços oferecidos pela oficina. |

Todos os recursos seguem o mesmo padrão REST:

```bash
# Criar
curl -X POST http://localhost:8082/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Pastilha de Freio Dianteira",
    "codigoFabricante": "PF-4521",
    "preco": 120.00,
    "quantidadeEstoque": 30
  }'

# Listar
curl http://localhost:8082/api/pecas

# Buscar por ID
curl http://localhost:8082/api/pecas/1

# Atualizar
curl -X PUT http://localhost:8082/api/pecas/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Pastilha de Freio Dianteira",
    "codigoFabricante": "PF-4521",
    "preco": 125.00,
    "quantidadeEstoque": 28
  }'

# Remover
curl -X DELETE http://localhost:8082/api/pecas/1
```

---

## 🔄 Fluxos de Negócio e Integração

O sistema se comunica e gerencia o diagnóstico e a execução através de 4 fluxos principais:

### 1. Solicitação e Início do Diagnóstico
* **Nome de Referência:** *Fluxo de Recebimento e Registro de Solicitação de Diagnóstico*
* **Descrição:** Inicialização do processo de diagnóstico de uma Ordem de Serviço a partir da solicitação emitida pelo `OS SERVICE`.
* **Sequência de Passos:**
    1. O `OS SERVICE` publica o evento de **Diagnóstico Solicitado** (mensagem `diagnostico-solicitado`) na fila SQS.
    2. O `EXECUTION SERVICE` consome essa mensagem de forma assíncrona.
    3. O `EXECUTION SERVICE` registra o início do diagnóstico da Ordem de Serviço, associando-a à Saga correspondente (`sagaId`).

---

### 2. Finalização do Diagnóstico e Geração do Orçamento
* **Nome de Referência:** *Fluxo de Conclusão de Diagnóstico e Notificação de Itens Identificados*
* **Descrição:** Ocorre quando o mecânico registra, via API, os insumos, peças e serviços necessários para a Ordem de Serviço.
* **Sequência de Passos:**
    1. Uma requisição é enviada ao endpoint `POST /diagnosticos/{ordemServicoId}/finalizar` do **EXECUTION SERVICE**, contendo os insumos, peças e serviços identificados.
    2. O **EXECUTION SERVICE** atualiza o status da Ordem de Serviço no banco de dados.
    3. O **EXECUTION SERVICE** dispara o evento de **Diagnóstico Finalizado** (mensagem `diagnostico-finalizado`) para o `OS SERVICE`, contendo os itens que serão utilizados na geração do orçamento pelo `BILLING SERVICE`.

---

### 3. Solicitação e Execução do Serviço
* **Nome de Referência:** *Fluxo de Execução de Ordem de Serviço Aprovada*
* **Descrição:** Trata do início e da conclusão da execução mecânica de uma Ordem de Serviço, após a aprovação do orçamento pelo cliente.
* **Sequência de Passos:**
    1. O **OS SERVICE** envia o evento de **Execução Solicitada** (mensagem `execucao-solicitada`), indicando que o orçamento foi aprovado e o serviço pode ser iniciado.
    2. O **EXECUTION SERVICE** consome o evento da fila SQS `execucao-solicitada` e atualiza o status da Ordem de Serviço para em execução.
    3. Ao concluir o serviço mecânico, uma requisição é enviada ao endpoint `POST /execucoes/{ordemServicoId}/finalizar`.
    4. O **EXECUTION SERVICE** dispara o evento de **Execução Finalizada** (mensagem `execucao-finalizada`) para o `OS SERVICE`.

---

### 4. Cancelamento por Reprovação de Orçamento ou Falha Operacional
* **Nome de Referência:** *Fluxo de Interrupção da Saga por Reprovação ou Falha*
* **Descrição:** Trata dos casos em que a Ordem de Serviço precisa ser interrompida, seja pela reprovação do orçamento pelo cliente, seja por uma falha operacional durante o diagnóstico ou a execução.
* **Sequência de Passos:**
    1. O **BILLING SERVICE** publica o evento de **Orçamento Reprovado** (mensagem `orcamento-reprovado-execution`) quando o cliente rejeita o orçamento, ou o próprio **EXECUTION SERVICE** identifica uma falha operacional (ex: `EQUIPAMENTO_DIAGNOSTICO_OFFLINE`, `INSUMOS_INSUFICIENTES`).
    2. O **EXECUTION SERVICE** cancela a Ordem de Serviço correspondente no banco de dados.
    3. Em caso de falha, o **EXECUTION SERVICE** publica o evento de **Falha na Execução** (mensagem `falha-execution-service`), informando o `MotivoErro` ao `OS SERVICE`.


### Fluxo de Orquestração da Ordem de Serviço (Saga Pattern)

O diagrama abaixo ilustra o ciclo de vida de uma ordem de serviço e a interação entre os microsserviços, com o `OS SERVICE` como orquestrador central da Saga.

```mermaid
sequenceDiagram
    autonumber
    actor Mecanico
    participant OS as OS SERVICE
    participant EX as EXECUTION SERVICE
    participant BL as BILLING SERVICE

    OS->>EX: Solicitar Diagnóstico (diagnostico-solicitado)
    Mecanico->>EX: Finalizar Diagnóstico (insumos/peças/serviços)
    EX-->>OS: Diagnóstico Finalizado (diagnostico-finalizado)
    OS->>BL: Solicitar Orçamento

    alt Orçamento Aprovado
        BL-->>OS: Orçamento Aprovado
        OS->>EX: Solicitar Execução (execucao-solicitada)
        Mecanico->>EX: Finalizar Execução
        EX-->>OS: Execução Finalizada (execucao-finalizada)
    else Orçamento Reprovado
        BL-->>EX: Orçamento Reprovado (orcamento-reprovado-execution)
        EX-->>OS: Ordem de Serviço Cancelada
    else Falha Operacional
        EX-->>OS: Falha na Execução (falha-execution-service)
    end
```

---

## 🧪 Executando os Testes

O projeto conta com testes unitários (JUnit 5) e testes de aceitação em BDD (Cucumber), cobrindo os fluxos de catálogo (insumos, peças, serviços):

```bash
./mvnw test
```

Os cenários Gherkin ficam em `src/test/resources/features` e utilizam o perfil `test` (banco H2 em memória, filas SQS desabilitadas).

## 📊 Qualidade de Código e SonarQube

A análise estática de código e os relatórios de cobertura de testes são gerenciados pelo **SonarQube**. O projeto atende a todos os critérios de qualidade estabelecidos pelo **Quality Gate**.

### Métricas Principais

| Métrica | Resultado | Status / Nota |
| :--- | :---: | :---: |
| **Quality Gate** | **Passed** | 🟢 Aprovado |
| **Cobertura de Testes (Coverage)** | **93.7%** | 🟢 |
| **Duplicações de Código** | **0.0%** | 🟢 |
| **Segurança (Security Issues)** | **0** | 🟢 Nota A |
| **Confiabilidade (Reliability Issues)** | **0** | 🟢 Nota A |
| **Manutenibilidade (Code Smells)** | **5** | 🟢 Nota A |
| **Security Hotspots** | **0** | 🟢 Nota A |

---

### Evidência de Análise (SonarQube)

![Relatório SonarQube - Oficina48_Execution_Service](./.github/assets/sonarqube.jpg)
![Relatório 2 SonarQube - Oficina48_Execution_Service](./.github/assets/sonarqube1.jpg)
> *Análise realizada sobre 809 linhas de código Java.*

## 🚀 Como Importar e Testar com o Postman

Na raiz do repositório, dentro da pasta `/postman`, estão disponíveis os arquivos de collection e environment. Para utilizá-los:
1. Abra o Postman.
2. Clique no botão **Import** (canto superior esquerdo).
3. Arraste e solte os arquivos JSON contidos na pasta `/postman`.
4. Selecione o Environment correspondente e teste os endpoints locais.