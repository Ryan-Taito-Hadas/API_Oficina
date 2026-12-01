# Documentação: Sistema de Oficina Mecânica

## 1. Domínio escolhido

**Oficina mecânica.** Uma oficina precisa controlar os veículos dos clientes, o estoque de peças e as ordens de serviço (OS) que registram cada manutenção. O domínio foi escolhido porque é fácil de entender e porque cada parte tem uma responsabilidade bem separada: cadastro de veículos, estoque de peças e execução dos serviços. Isso combina naturalmente com uma arquitetura de microsserviços.

## 2. Propósito da aplicação

Em muitas oficinas pequenas, o controle é feito em papel ou em planilhas soltas. Isso causa três problemas frequentes:

- não se sabe com precisão quantas peças restam em estoque;
- não fica registrado quando foi a última revisão de cada veículo nem com qual quilometragem;
- abre-se OS com peças que não existem em estoque.

A aplicação resolve esses pontos:

- Ao **abrir** uma OS, verifica se o veículo existe e se há estoque suficiente das peças.
- Ao **finalizar** uma OS, dá **baixa automática no estoque** e **atualiza o histórico do veículo** (quilometragem e data da última revisão).

## 3. Arquitetura

```mermaid
flowchart LR
    Cliente([Cliente HTTP<br/>Postman / navegador])

    subgraph Oficina
        OS[ordem-servico<br/>:8083]
        V[veiculo<br/>:8081]
        P[peca<br/>:8082]
        R{{RabbitMQ<br/>exchange fanout<br/>oficina.ordem-finalizada}}
    end

    DBOS[(H2<br/>ordem-servico)]
    DBV[(H2<br/>veiculo)]
    DBP[(H2<br/>peca)]

    Cliente --> OS
    Cliente --> V
    Cliente --> P

    OS -- "GET /veiculos/{id}<br/>(síncrono - RestClient)" --> V
    OS -- "GET /pecas/{id}<br/>(síncrono - RestClient)" --> P

    OS -- "publica OS finalizada<br/>(assíncrono)" --> R
    R -- "fila veiculo.ordem-finalizada" --> V
    R -- "fila peca.ordem-finalizada" --> P

    OS --- DBOS
    V --- DBV
    P --- DBP
```

Cada microsserviço é uma aplicação Spring Boot independente, com porta e banco H2 próprios. Em execução com Docker Compose, cada serviço roda em seu contêiner, e o RabbitMQ roda em um contêiner separado.

| Serviço | Porta | Banco | Tecnologias principais |
|---|---|---|---|
| veiculo | 8081 | H2 (`data/veiculo`) | Spring Web, Spring Data JPA, Spring AMQP (consumidor) |
| peca | 8082 | H2 (`data/peca`) | Spring Web, Spring Data JPA, Spring AMQP (consumidor) |
| ordem-servico | 8083 | H2 (`data/ordem-servico`) | Spring Web, Spring Data JPA, RestClient, Spring AMQP (produtor) |
| rabbitmq | 5672 / 15672 | - | Broker de mensagens (painel em `http://localhost:15672`) |

## 4. Descrição dos microsserviços

### veiculo (porta 8081)

Responsável pelo **cadastro de veículos e de seus donos**.

- CRUD completo em `/veiculos`.
- Campos: placa, modelo, ano, nome e telefone do cliente, quilometragem e data da última revisão.
- **Consome** a mensagem de OS finalizada. Ao recebê-la, atualiza a quilometragem do veículo (se a nova for maior) e grava a data da última revisão.

### peca (porta 8082)

Responsável pelo **estoque de peças**.

- CRUD completo em `/pecas`.
- Campos: nome, preço e quantidade em estoque.
- **Consome** a mensagem de OS finalizada. Ao recebê-la, dá baixa no estoque de cada peça utilizada na OS.

### ordem-servico (porta 8083)

Responsável pelas **ordens de serviço**.

- `POST /ordens`: abre uma OS. Consulta de forma síncrona o serviço `veiculo` (o veículo existe?) e o serviço `peca` (a peça existe? há estoque suficiente?). Grava o preço de cada peça e calcula o valor total (peças + mão de obra). Status inicial: `ABERTA`.
- `GET /ordens` e `GET /ordens/{id}`: consultas.
- `PUT /ordens/{id}/finalizar`: muda o status para `FINALIZADA`, grava a data e **publica** uma mensagem no RabbitMQ com o veículo, a quilometragem e as peças usadas.

| Método | Endpoint | Serviço | Resposta |
|---|---|---|---|
| POST | /veiculos | veiculo | 201 |
| GET | /veiculos | veiculo | 200 |
| GET | /veiculos/{id} | veiculo | 200 ou 404 |
| PUT | /veiculos/{id} | veiculo | 200 ou 404 |
| DELETE | /veiculos/{id} | veiculo | 204 ou 404 |
| POST | /pecas | peca | 201 |
| GET | /pecas | peca | 200 |
| GET | /pecas/{id} | peca | 200 ou 404 |
| PUT | /pecas/{id} | peca | 200 ou 404 |
| DELETE | /pecas/{id} | peca | 204 ou 404 |
| POST | /ordens | ordem-servico | 201, 400 ou 503 |
| GET | /ordens | ordem-servico | 200 |
| GET | /ordens/{id} | ordem-servico | 200 ou 404 |
| PUT | /ordens/{id}/finalizar | ordem-servico | 200, 400 ou 404 |

## 5. Fluxo de dados

### 5.1 Abertura da OS (comunicação síncrona com RestClient)

```mermaid
sequenceDiagram
    participant C as Cliente
    participant OS as ordem-servico
    participant V as veiculo
    participant P as peca

    C->>OS: POST /ordens
    OS->>V: GET /veiculos/{id}
    V-->>OS: 200 (ou 404 → OS responde 400)
    loop para cada peça
        OS->>P: GET /pecas/{id}
        P-->>OS: 200 com preço e estoque (ou 404 → 400)
    end
    OS->>OS: valida estoque, calcula total e salva (ABERTA)
    OS-->>C: 201 Created
```

A comunicação é **síncrona** porque o cliente precisa da resposta imediata: a OS só pode ser aberta se o veículo existir e houver peças em estoque. Se `veiculo` ou `peca` estiver fora do ar, `ordem-servico` responde `503`.

### 5.2 Finalização da OS (comunicação assíncrona com RabbitMQ)

```mermaid
sequenceDiagram
    participant C as Cliente
    participant OS as ordem-servico
    participant R as RabbitMQ
    participant V as veiculo
    participant P as peca

    C->>OS: PUT /ordens/{id}/finalizar
    OS->>OS: status = FINALIZADA, salva
    OS->>R: publica mensagem (exchange fanout)
    OS-->>C: 200 OK
    R-->>P: fila peca.ordem-finalizada
    P->>P: baixa no estoque de cada peça
    R-->>V: fila veiculo.ordem-finalizada
    V->>V: atualiza quilometragem e data da última revisão
```

A comunicação é **assíncrona** porque a finalização não precisa esperar estoque e veículo serem atualizados. A OS responde na hora, e os outros serviços processam a mensagem em seguida. Se `peca` ou `veiculo` estiver fora do ar, a mensagem fica guardada na fila e é processada quando o serviço voltar.

A exchange é do tipo **fanout**: uma única mensagem publicada é entregue para todas as filas ligadas a ela. Assim, o `ordem-servico` não precisa saber quem vai consumir o evento.

Exemplo da mensagem publicada:

```json
{
  "ordemId": 1,
  "veiculoId": 1,
  "quilometragem": 52000,
  "dataFinalizacao": "2026-12-03",
  "itens": [
    { "pecaId": 1, "quantidade": 4 },
    { "pecaId": 2, "quantidade": 1 }
  ]
}
```

**Efeitos verificáveis:** depois de finalizar a OS, `GET /pecas` mostra o estoque reduzido, e `GET /veiculos/{id}` mostra a nova quilometragem e a `dataUltimaRevisao` preenchida.
