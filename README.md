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
| Loester Botelho | Java |
| Loaster | Java |

## Projeto

O **Radar de Iniciativas** reúne dados fictícios de diferentes unidades de negócio em um painel web. A visão executiva permite acompanhar iniciativas, prazos, bloqueios e possíveis sobreposições.

## Tecnologias

| Componente | Tecnologia | Uso previsto |
| --- | --- | --- |
| Backend | Java 25 e Spring Boot 4.1.1 | API REST e sincronização das fontes simuladas |
| Frontend | Angular 22 | Tabela executiva e quadro por unidade |
| Ambiente de desenvolvimento | Docker Compose, JDK 25 e Node.js 24 LTS | Execução em contêineres e validação na CI |
| Integração contínua | GitHub Actions | Verificação dos pré-requisitos e da estrutura em PRs para `main` |

## Preparar com Docker Compose

No Windows, inicie o Docker Desktop e habilite a integração com sua distribuição WSL. Na raiz do clone, confira o Docker e valide os dois contêineres.

```bash
docker info
docker compose config --quiet
docker compose run --rm --no-deps -T --workdir /workspace backend mvn --version
docker compose run --rm --no-deps -T --workdir /workspace frontend node --version
```

Os comandos acima conferem o ambiente antes da integração do código da aplicação. O Compose espera um projeto Spring Boot com Maven em `backend/` e um projeto Angular CLI em `frontend/`, com `package-lock.json` e um script `npm start` que execute `ng serve`. Se o time usar outras pastas, defina `BACKEND_DIR` e `FRONTEND_DIR` com caminhos relativos à raiz do repositório.

Quando os dois projetos estiverem nessas pastas, suba os serviços.

```bash
docker compose up
```

- Painel em http://localhost:4200
- API em http://localhost:8080. No Angular, use caminhos relativos como `/api/initiatives`. O proxy de desenvolvimento encaminha essas chamadas ao backend.
- Para encerrar e remover os contêineres do projeto, use `docker compose down`.

### Validação sem Docker

Se você estiver usando ferramentas instaladas no WSL ou Linux, selecione o JDK 25 e, se usa nvm, rode `nvm install` e `nvm use`. Confira as versões com `bash scripts/check-environment.sh`.
