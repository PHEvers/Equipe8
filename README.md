# GMUD — Sistema de Gerenciamento de Mudanças

[![GMUD CI/CD](https://github.com/maratona-dev/maratona-final/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/maratona-dev/maratona-final/actions/workflows/docker-publish.yml)

## Acesso à aplicação

**Swagger UI**

http://localhost:8080/swagger-ui/index.html

**Usuários padrão**

| Perfil | Usuário | Senha |
|---|---|---|
| Administrador | `admin` | `Admin@123` |
| Gestor | `gestor` | `Admin@123` |
| Usuário | `user` | `Admin@123` |

> **Atenção:** As credenciais acima são destinadas ao ambiente de desenvolvimento. Altere-as antes de utilizar o sistema em produção.

## Pré-requisitos

- Docker
- Docker Compose
- Git

Para execução local sem Docker:
- Java 25
- Maven

## Configuração do ambiente

Copie o arquivo de exemplo:

```bash
cp .env.example .env
```

Edite o arquivo `.env` e configure as variáveis necessárias para o ambiente de execução.

> **Importante:** Não compartilhe o arquivo `.env` nem o envie para o GitHub. Ele pode conter senhas, tokens e outras informações sensíveis.

## Executando com Docker Compose

Inicie a aplicação:

```bash
docker compose up -d
```

Verifique o status dos containers:

```bash
docker compose ps
```

Acompanhe os logs em tempo real:

```bash
docker compose logs -f
```

A aplicação estará disponível conforme as portas configuradas no `docker-compose.yml`.

## Gerenciamento dos containers

| Comando | Descrição |
|---|---|
| `docker compose up -d` | Inicia os containers em segundo plano. |
| `docker compose ps` | Lista os containers e seus status. |
| `docker compose logs` | Exibe os logs dos containers. |
| `docker compose logs -f` | Acompanha os logs em tempo real. |
| `docker compose stop` | Para os containers sem removê-los. |
| `docker compose start` | Inicia containers anteriormente parados. |
| `docker compose restart` | Reinicia os containers. |
| `docker compose down` | Para e remove os containers e a rede do projeto. |

> **Atenção:** `docker compose down -v` também remove os volumes associados. Utilize com cuidado, pois isso pode apagar os dados persistidos.

## Banco de dados PostgreSQL

### Acessando o banco

Para verificar se o PostgreSQL está disponível:

```bash
docker compose exec postgres pg_isready -U postgres -d gmud
```

Para acessar o terminal do PostgreSQL:

```bash
docker compose exec postgres psql -U postgres -d gmud
```

### Consultas úteis

```sql
-- Verificar banco, usuário e versão
SELECT current_database(), current_user, version();

-- Listar tabelas
\dt

-- Listar schemas
\dn

-- Verificar tamanho do banco
SELECT pg_size_pretty(pg_database_size('gmud'));

-- Sair do terminal
\q
```

### Reinicialização do banco

Para recriar o banco manualmente, conecte-se primeiro ao banco `postgres`:

```sql
\c postgres

DROP DATABASE gmud;
CREATE DATABASE gmud;
```

> **Atenção:** Essa operação apaga os dados do banco `gmud`. Execute somente quando necessário.

## Executando localmente com Maven

Para executar a aplicação sem Docker:

```bash
mvn spring-boot:run
```

Para gerar o pacote:

```bash
mvn clean package
```

## Testes e cobertura de código

Executar os testes:

```bash
mvn test
```

Executar a validação completa do projeto:

```bash
mvn verify
```

Gerar o relatório de cobertura JaCoCo:

```bash
mvn jacoco:report
```

Após a geração, o relatório HTML estará disponível em:

```text
target/site/jacoco/index.html
```

No Windows, abra o relatório com:

```powershell
Start-Process target\site\jacoco\index.html
```

Gerar o pacote sem executar os testes:

```bash
mvn clean package -DskipTests
```

## Encerrando a aplicação

Para parar e remover os containers:

```bash
docker compose down
```

Os volumes persistentes são preservados, salvo quando removidos explicitamente.

---

**Projeto:** GMUD  
**Repositório:** https://github.com/maratona-dev/maratona-final