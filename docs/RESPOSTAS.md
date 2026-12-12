# Respostas — Situação de Aprendizagem: Monitoramento de Máquinas

## a) Como o controle de versão contribui para a rastreabilidade do projeto?
O Git registra cada alteração em um commit, com autor, data, mensagem e diferenças exatas no código. Com isso, é possível saber **quem mudou o quê, quando e por quê**, comparar versões e voltar a uma versão estável se algo quebrar. As branches (`main`, `develop`, `feature/*`) separam o trabalho em andamento do código estável, e os merges ou pull requests documentam quando cada funcionalidade entrou no projeto. Ao vincular cada execução do pipeline e cada deploy a um commit, também é possível identificar qual alteração causou um erro.

## b) Qual é a importância dos testes automatizados em um processo de CI/CD?
Os testes são o "portão de qualidade" do pipeline. A cada push, os 14 testes com JUnit 5 e MockMvc verificam se os endpoints respondem com os dados e os códigos HTTP corretos (200, 201, 204, 400, 404). Se uma alteração quebrar algo, o pipeline falha antes de o código chegar à `main` e à produção. Isso reduz erros, dá segurança para refatorar, substitui verificações manuais repetitivas e sem padrão, e permite entregar com mais frequência.

## c) Como o Docker ajuda a padronizar o ambiente da aplicação?
O `Dockerfile` descreve o ambiente inteiro: a versão do Java (Temurin 21), o processo de build com Maven e o comando de execução. A mesma imagem roda igual na máquina do desenvolvedor, no servidor de testes e no Render, o que elimina o problema do "na minha máquina funciona". O build em duas etapas (multi-stage) gera uma imagem final menor, só com o JRE e o JAR.

## d) Quais etapas foram automatizadas no pipeline?
No GitHub Actions (`.github/workflows/pipeline.yml`), disparado a cada push ou pull request:
1. Download do código-fonte (checkout);
2. Configuração do Java 21 com cache do Maven;
3. Instalação das dependências;
4. Compilação da aplicação;
5. Execução dos testes automatizados (JUnit 5 + MockMvc);
6. Geração do arquivo JAR;
7. Publicação do relatório de testes e do JAR como artefatos.

Além disso, o Render faz o **deploy automático** a cada push na branch `main`: constrói a imagem Docker e publica a nova versão.

## e) Como o monitoramento contribui para melhorar a disponibilidade da aplicação?
O endpoint `/status` permite verificar a qualquer momento se a API está online. Ele pode ser usado como *health check* pelo Render (configurado em `healthCheckPath: /status` no `render.yaml`) ou por ferramentas externas, como o UptimeRobot, que alertam a equipe quando a aplicação cai. Os logs e métricas do Render (CPU, memória, erros) ajudam a detectar problemas antes que afetem os usuários e a encontrar a causa mais rápido. Quanto menor o tempo para perceber e corrigir uma falha, maior a disponibilidade.

## f) Quais problemas poderiam ocorrer se o deploy continuasse sendo manual?
- Erros humanos: esquecer um passo, copiar o arquivo errado ou usar uma configuração diferente;
- Publicação de código não testado ou que não compila;
- Ambientes diferentes entre servidores ("funciona aqui, não lá");
- Demora e dependência de uma pessoa específica para publicar;
- Pouca rastreabilidade: difícil saber qual versão está no ar;
- Rollback lento e arriscado quando algo dá errado;
- Falhas frequentes e atrasos na entrega, exatamente os problemas relatados pela CloudTech.

## g) Como a equipe poderia melhorar o processo DevOps em uma próxima versão?
- Usar um banco de dados persistente (PostgreSQL no Render, com Spring Data JPA) no lugar do armazenamento em memória;
- Proteger a branch `main`, exigindo pull request com revisão e pipeline aprovado para o merge;
- Adicionar uma etapa de deploy no pipeline (CD), com um ambiente de homologação ligado à `develop`;
- Medir a cobertura de testes (JaCoCo) e a qualidade do código (SonarCloud);
- Usar o Spring Boot Actuator (`/actuator/health`, métricas) e alertas de disponibilidade;
- Documentar a API com Swagger/OpenAPI;
- Versionar releases com tags (`v1.0.0`) e changelog;
- Adicionar autenticação e varredura de vulnerabilidades nas dependências (Dependabot).
