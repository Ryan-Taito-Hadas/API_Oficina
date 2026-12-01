# Oficina Mecânica: Microsserviços com Spring Boot e RabbitMQ

Projeto final da disciplina de APIs e Microsserviços.

Aplicação para uma oficina mecânica, composta por 3 microsserviços:

| Serviço | Porta | Responsabilidade |
|---|---|---|
| `veiculo` | 8081 | Cadastro de veículos e clientes; histórico de revisão |
| `peca` | 8082 | Estoque de peças |
| `ordem-servico` | 8083 | Abertura e finalização de ordens de serviço |

- **Comunicação síncrona (RestClient):** `ordem-servico` consulta `veiculo` e `peca` ao abrir uma OS.
- **Comunicação assíncrona (RabbitMQ):** ao finalizar uma OS, `ordem-servico` publica uma mensagem; `peca` dá baixa no estoque e `veiculo` atualiza a quilometragem e a data da última revisão.

A documentação completa (domínio, arquitetura, diagramas e fluxo de dados) está em [DOCUMENTACAO.md](DOCUMENTACAO.md).

## Tecnologias

- Java 17
- Spring Boot 4.1.1 (Spring Web, Spring Data JPA, Spring AMQP)
- H2 Database (um banco por serviço)
- Lombok
- RabbitMQ 4
- Docker e Docker Compose

## Pré-requisitos

- JDK 17 ou superior
- Maven (ou o `mvnw` incluído em cada projeto)
- Docker Desktop

## Estrutura

```
oficina/
├── compose.yaml
├── requisicoes.http
├── veiculo/
├── peca/
└── ordem-servico/
```

Cada pasta de serviço é um projeto Maven independente, com `pom.xml`, `Dockerfile` e `src/`.

## Opção 1: executar tudo com Docker Compose

1. Gere o JAR de cada serviço, a partir da pasta `oficina`:

   ```
   cd veiculo
   mvn clean package
   cd ../peca
   mvn clean package
   cd ../ordem-servico
   mvn clean package
   cd ..
   ```

   Sem Maven instalado, use `.\mvnw clean package` (Windows) ou `./mvnw clean package` (Linux/Mac) dentro de cada pasta.

2. Suba o RabbitMQ e os três serviços:

   ```
   docker compose up --build
   ```

3. Para parar: `Ctrl+C` ou `docker compose down`. Para apagar também os dados: `docker compose down -v`.

## Opção 2: executar os serviços pelo VS Code

1. Suba apenas o RabbitMQ:

   ```
   docker compose up -d rabbitmq
   ```

2. Abra a pasta `oficina` no VS Code. Em **Run and Debug** (Ctrl+Shift+D), inicie `VeiculoApplication`, `PecaApplication` e `OrdemServicoApplication`. As configurações já estão em `.vscode/launch.json`.

## Endereços úteis

| O quê | Endereço |
|---|---|
| API de veículos | http://localhost:8081/veiculos |
| API de peças | http://localhost:8082/pecas |
| API de ordens de serviço | http://localhost:8083/ordens |
| Painel do RabbitMQ | http://localhost:15672 (usuário `guest`, senha `guest`) |
| Console H2 | http://localhost:808X/h2-console (JDBC URL `jdbc:h2:file:./data/<servico>`, usuário `admin`, sem senha) |

## Testando o fluxo completo

O arquivo `requisicoes.http` tem todas as requisições prontas. Ele funciona com a extensão **REST Client** do VS Code; os mesmos dados podem ser usados no Postman.

1. `POST /veiculos`: cadastra um veículo com 50000 km.
2. `POST /pecas`: cadastra óleo (estoque 20) e filtro (estoque 10).
3. `POST /ordens`: abre uma OS usando 4 óleos e 1 filtro, com 52000 km.
4. `PUT /ordens/1/finalizar`: finaliza a OS e publica a mensagem no RabbitMQ.
5. `GET /pecas`: o estoque do óleo passa para 16 e o do filtro para 9.
6. `GET /veiculos/1`: a quilometragem passa para 52000 e `dataUltimaRevisao` fica preenchida.

Também há exemplos de erro: veículo inexistente, estoque insuficiente e OS já finalizada.
