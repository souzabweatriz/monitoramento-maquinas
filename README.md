# Monitoramento de Máquinas Industriais — CloudTech Solutions

![CI](../../actions/workflows/pipeline.yml/badge.svg)

API REST em **Java 21 + Spring Boot 3.5** para monitorar máquinas industriais: cadastro de máquinas, registro de produção (consumo em kW, horário de acionamento e peças produzidas), histórico de produção e consumo, e status da aplicação.

O projeto aplica práticas de **DevOps**: versionamento com Git/GitHub (fluxo `main` / `develop` / `feature/*`), testes automatizados com **JUnit 5 + MockMvc**, integração contínua com **GitHub Actions** e deploy em nuvem no **Render** (via Docker).

- **Repositório:** `https://github.com/<seu-usuario>/monitoramento-maquinas`
- **URL pública (Render):** `https://<seu-app>.onrender.com`

---

## Estrutura do projeto

```
monitoramento-maquinas/
├── src/
│   ├── main/java/com/cloudtech/monitoramento/
│   │   ├── MonitoramentoApplication.java   # Classe principal
│   │   ├── models/                         # Maquina, Producao, HistoricoMaquina
│   │   ├── controller/                     # MaquinaController, ProducaoController, HomeController
│   │   ├── service/                        # Regras de negócio e armazenamento em memória
│   │   └── exception/                      # Tratamento de erros (404, 400)
│   ├── main/resources/application.properties
│   └── test/java/.../controller/MaquinaControllerTest.java   # Testes JUnit 5 + MockMvc
├── tests/
│   └── thunder-client-maquinas.json        # Coleção de testes manuais (Thunder Client)
├── docs/
│   └── RESPOSTAS.md                        # Respostas das perguntas da atividade
├── Dockerfile                              # Imagem usada no deploy no Render
├── render.yaml                             # Blueprint do Render
├── pom.xml
├── README.md
├── .gitignore
└── .github/workflows/pipeline.yml          # Pipeline de CI
```

> Os testes automatizados ficam em `src/test`, que é a pasta padrão do Maven. A pasta `tests/` guarda os testes manuais (coleção do Thunder Client).

---

## Endpoints

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| GET | `/` | Página inicial com a lista de endpoints | 200 |
| GET | `/status` | Status da aplicação (RF05) | 200 |
| GET | `/versao` | Versão da aplicação | 200 |
| GET | `/maquinas` | Lista as máquinas cadastradas (RF03) | 200 |
| GET | `/maquinas/{id}` | Consulta uma máquina | 200, 404 |
| POST | `/maquinas/cadastro` | Cadastra uma máquina (RF01) | 201, 400 |
| PUT | `/maquinas/alterar/{id}` (ou `/maquinas/{id}`) | Atualiza uma máquina | 200, 400, 404 |
| DELETE | `/maquinas/deletar/{id}` (ou `/maquinas/{id}`) | Exclui a máquina e seus registros de produção | 204, 404 |
| GET | `/maquinas/{id}/historico` | Histórico de produção e consumo, com totais | 200, 404 |
| GET | `/producao` | Lista os registros de produção (RF04). Filtro opcional: `?maquinaId=1` | 200 |
| GET | `/producao/{id}` | Consulta um registro de produção | 200, 404 |
| POST | `/producao` | Registra dados de produção (RF02) | 201, 400, 404 |
| PUT | `/producao/{id}` | Atualiza um registro de produção | 200, 400, 404 |
| DELETE | `/producao/{id}` | Exclui um registro de produção | 204, 404 |

### Exemplos

**POST `/maquinas/cadastro`**
```json
{
  "nome": "Máquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operação"
}
```
Resposta `201 Created`:
```json
{ "id": 3, "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" }
```

**POST `/producao`**
```json
{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

**GET `/status`**
```json
{ "status": "online", "mensagem": "Aplicação de monitoramento em execução" }
```

**GET `/maquinas/1/historico`**
```json
{
  "maquina": { "id": 1, "nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação" },
  "totalRegistros": 1,
  "totalPecasProduzidas": 150,
  "consumoTotalKw": 12.5,
  "consumoMedioKw": 12.5,
  "registros": [ { "id": 1, "maquinaId": 1, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150, "dataRegistro": "..." } ]
}
```

**Erros.** Dados inválidos retornam `400` com a lista de campos com problema. Um id inexistente retorna `404`:
```json
{ "timestamp": "...", "status": 404, "erro": "Not Found", "mensagem": "Máquina com id 99 não encontrada" }
```

> Os dados ficam em memória. A aplicação já inicia com 2 máquinas e 1 registro de produção de exemplo, e os dados voltam ao estado inicial a cada reinício ou novo deploy.

---

## Como executar

Pré-requisitos: **Java 21+** e **Maven 3.9+**.

```bash
# executar a aplicação (http://localhost:8080)
mvn spring-boot:run

# executar os testes automatizados
mvn test

# gerar o JAR e executá-lo
mvn clean package
java -jar target/monitoramento-maquinas.jar
```

A porta vem da variável de ambiente `PORT` (padrão `8080`), por meio de `server.port=${PORT:8080}`.

### Com Docker
```bash
docker build -t monitoramento-maquinas .
docker run -p 8080:8080 monitoramento-maquinas
```

---

## Testes

### Automatizados (JUnit 5 + MockMvc)
O arquivo `src/test/java/com/cloudtech/monitoramento/controller/MaquinaControllerTest.java` tem 14 testes:

- `GET /` responde 200 (página inicial)
- `GET /status` retorna `"online"` com 200
- `GET /versao` retorna a versão
- cadastro de máquina retorna 201; com dados inválidos retorna 400
- listagem de máquinas, consulta por id e 404 para id inexistente
- atualização (PUT) e exclusão (DELETE → 204)
- registro de produção (consumo, horário e peças) retorna 201
- produção para máquina inexistente retorna 404; horário inválido retorna 400
- consulta de produção por máquina e histórico consolidado
- atualização e exclusão de registro de produção

### Manuais (Thunder Client)
No VS Code, abra **Thunder Client → Collections → menu → Import** e selecione `tests/thunder-client-maquinas.json`. A variável `baseUrl` vale `http://localhost:8080`. Para testar em produção, troque-a pela URL do Render.

---

## Integração contínua (GitHub Actions)

O workflow `.github/workflows/pipeline.yml` roda a cada `push` em `main`, `develop` e `feature/**`, e a cada pull request para `main` ou `develop`. Etapas:

1. Baixar o código (`actions/checkout`)
2. Configurar o Java 21 (Temurin) com cache do Maven
3. Instalar as dependências (`mvn dependency:go-offline`)
4. Compilar (`mvn compile`)
5. Executar os testes JUnit 5 + MockMvc (`mvn test`)
6. Gerar o JAR (`mvn package`)
7. Publicar o relatório dos testes e o JAR como artefatos do workflow

---

## Deploy no Render

O deploy usa o `Dockerfile` e o Blueprint `render.yaml`, que já define o tipo de serviço (web, Docker, plano free), a branch `main`, o health check em `/status` e o deploy automático.

1. Envie o projeto para o GitHub (branch `main`).
2. No [Render](https://dashboard.render.com): **New → Blueprint**, conecte a conta do GitHub e selecione o repositório. O Render lê o `render.yaml` e cria o serviço `monitoramento-maquinas`.
   - Alternativa: **New → Web Service**, escolha o repositório, **Language: Docker**, **Instance type: Free**, e em **Advanced → Health Check Path** coloque `/status`.
3. O Render constrói a imagem Docker e publica a aplicação em `https://monitoramento-maquinas-xxxx.onrender.com`.
4. A porta vem da variável `PORT` (padrão `10000`), que o próprio Render define. Ela é lida por `server.port=${PORT:8080}`.
5. A cada novo push na `main`, o Render faz um novo deploy (`autoDeploy: true`).
6. Valide em produção: `https://<seu-app>.onrender.com/status`.

> No plano free, o serviço "dorme" depois de 15 minutos sem acesso. A primeira requisição depois disso leva de 30 a 60 segundos para responder.

---

## Fluxo de versionamento

```
main      ← versão estável, publicada no Render
develop   ← integração das funcionalidades
feature/cadastro-maquinas, feature/producao, feature/testes, feature/pipeline-ci, feature/deploy-render
```
Cada funcionalidade é desenvolvida em uma branch `feature/*`, integrada na `develop` por merge ou pull request e, depois de validada, levada para a `main`.
