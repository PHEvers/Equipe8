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

## Projeto

O **Radar de Iniciativas** reúne dados fictícios de diferentes unidades de negócio em um painel web. A visão executiva permite acompanhar iniciativas, prazos, bloqueios e possíveis sobreposições.

## Tecnologias

| Componente | Tecnologia | Uso previsto |
| --- | --- | --- |
| Backend | Java 25 e Spring Boot 4.1.1 | API REST e sincronização das fontes simuladas |
| Frontend web | Angular 22 | Tabela executiva e quadro por unidade |
| Aplicativo | Flutter 3.44 e Dart | Cliente Android com API Dart para testes em Dev |
| Ambiente de desenvolvimento | Docker Compose, JDK 25 e Node.js 24 LTS | Execução em contêineres e validação na CI |
| Integração contínua | GitHub Actions | Validação de PRs para `dev` e `main` e geração do ZIP Angular após push |

## Estrutura do repositório

| Pasta | Conteúdo |
| --- | --- |
| `front/` | Frontend Angular e versão do Node.js |
| `front/flutter/` | Workspace Flutter com aplicativo, API Dart e pacote compartilhado |
| `back/` | Backend Spring Boot e versão do Java |
| `devops/` | Docker Compose, proxy de desenvolvimento e scripts de validação |

Os workflows do GitHub Actions ficam em `.github/workflows/`.

## Preparar com Docker Compose

No Windows, inicie o Docker Desktop e habilite a integração com sua distribuição WSL. Na raiz do clone, confira o Docker e valide os dois contêineres.

```bash
docker info
docker compose -f devops/compose.yaml config --quiet
docker compose -f devops/compose.yaml run --rm --no-deps -T --workdir /workspace backend mvn --version
docker compose -f devops/compose.yaml run --rm --no-deps -T --workdir /workspace frontend node --version
```

Os comandos acima conferem o ambiente antes da integração do código da aplicação. O Compose espera um projeto Spring Boot com Maven em `back/` e um projeto Angular CLI em `front/`, com `package-lock.json` e um script `npm start` que execute `ng serve`. Se o time usar outras pastas, defina `BACKEND_DIR` e `FRONTEND_DIR` com caminhos relativos à raiz do repositório.

Para rodar o Hello World do Angular enquanto o backend está em desenvolvimento, suba só o frontend.

```bash
docker compose -f devops/compose.yaml up --no-deps frontend
```

Quando os dois projetos estiverem nessas pastas, suba os serviços.

```bash
docker compose -f devops/compose.yaml up
```

- Painel em http://localhost:4200
- API em http://localhost:8080. No Angular, use caminhos relativos como `/api/initiatives`. O proxy de desenvolvimento encaminha essas chamadas ao backend.
- Para encerrar e remover os contêineres do projeto, use `docker compose -f devops/compose.yaml down`.

### Validação sem Docker

Se você estiver usando ferramentas instaladas no WSL ou Linux, selecione o JDK 25 e, se usa nvm, rode `nvm install` e `nvm use` dentro de `front/`. Na raiz do clone, confira as versões com `bash devops/scripts/check-environment.sh`.

## Desenvolver com Flutter

Siga o [guia do Flutter](front/flutter/README.md) para instalar as dependências, subir a API Dart e testar no Chrome ou no emulador Android. A API Dart usa a porta `8080` por padrão, a mesma do Spring Boot no Compose. Rode uma por vez nessa porta.

O workflow **Flutter CI** valida o aplicativo e roda os testes dos pacotes Dart. O fluxo de build e publicação do Angular segue descrito abaixo.

## Deploy na AWS

Use **Radar Flutter** para abrir a tela de login. A raiz de cada ambiente serve a página Angular. O endpoint `/health` verifica a disponibilidade da API Dart.

| Ambiente | Branch | Radar Flutter | Angular | Saúde da API Dart |
| --- | --- | --- | --- | --- |
| Dev | `dev` | [Radar Flutter Dev](https://d33qf9ypp0f32m.cloudfront.net/flutter/index.html) | [Angular Dev](https://d33qf9ypp0f32m.cloudfront.net/) | [Health check Dev](https://d33qf9ypp0f32m.cloudfront.net/health) |
| Produção | `main` | [Radar Flutter Produção](https://d2yrtje8uw8udx.cloudfront.net/flutter/index.html) | [Angular Produção](https://d2yrtje8uw8udx.cloudfront.net/) | [Health check Produção](https://d2yrtje8uw8udx.cloudfront.net/health) |

Cada push em `dev` ou `main` gera um ZIP no GitHub Actions. A publicação do Angular é manual e usa um bucket S3 privado por ambiente, servido por CloudFront com HTTPS e OAC. Consulte o [guia de DevOps](devops/README.md) para ver os recursos da AWS, publicar uma versão e validar o ambiente.
