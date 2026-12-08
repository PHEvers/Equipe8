# Equipe 8

Repositório da Equipe 8 para o Hackathon de DevOps do +Dev2Blu.

## Integrantes

| Integrante | Área |
| --- | --- |
| Matheus Arevalo Esteves | Java |
| Gabriel de Souza Pereira | C# |
| Kauã Rodrigo Vingla França | Flutter |
| Henrique Fragoso Fagundes | C# |
| Pedro Henrique Evers | DevOps |
| Loaster | Java |

## Projeto

O **Radar de Iniciativas** reúne dados fictícios de diferentes unidades de negócio em um painel web. A visão executiva permite acompanhar iniciativas, prazos, bloqueios e possíveis sobreposições.

## Tecnologias

| Componente | Tecnologia | Uso previsto |
| --- | --- | --- |
| Backend | Java 25 e Spring Boot 4.1.1 | API REST e sincronização das fontes simuladas |
| Frontend | Angular 22 | Tabela executiva e quadro por unidade |
| Ambiente de desenvolvimento | JDK 25 e Node.js 24 LTS (24.15.0 ou superior na série 24) | Execução local e CI |
| Integração contínua | GitHub Actions | Verificação dos pré-requisitos e da estrutura em PRs para `main` |

## Preparar o ambiente local

1. Instale o **JDK 25** e confira se `java` e `javac` estão disponíveis no terminal em que você vai trabalhar. No Windows com WSL, use o JDK do ambiente Linux.
2. Se usa **nvm** no WSL ou Linux, rode os comandos abaixo na raiz do clone. Eles leem a versão configurada em `.nvmrc`. Com outro gerenciador, selecione o Node.js 24 (a partir de 24.15.0).

   ```bash
   nvm install
   nvm use
   ```

3. Valide os pré-requisitos e o repositório no mesmo terminal.

   ```bash
   bash scripts/check-environment.sh
   bash scripts/smoke-test.sh
   ```

Para preparar a futura execução em contêineres, confira também se `docker info` acessa o daemon e se `docker compose version` retorna uma versão. Os comandos para iniciar a aplicação serão adicionados quando o backend e o frontend forem integrados ao repositório.
