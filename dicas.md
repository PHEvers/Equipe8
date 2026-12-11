[![gmud CI/CD](https://github.com/maratona-dev/maratona-final/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/maratona-dev/maratona-final/actions/workflows/docker-publish.yml)



## Usuários padrão

```
admin / Admin@123  
gestor / Admin@123
user / Admin@123
```


```
docker volume create gmud-postgres-data
```

```
docker run -d --name gmud-postgres -e POSTGRES_DB=gmud -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -v gmud-postgres-data:/var/lib/postgresql/data --restart unless-stopped postgres:17-alpine
```

```
docker exec -it gmud-postgres pg_isready -U postgres -d gmud

docker exec -it gmud-postgres psql -U postgres -d gmud

SELECT current_database(), current_user, version();

\dt

\dn

SELECT pg_size_pretty(pg_database_size('gmud'));

\q

\c postgres
DROP DATABASE gmud;
CREATE DATABASE gmud;

mvn clean package
mvn spring-boot:run
```

# comandos uteis
```
mvn verify
start target\site\jacoco\index.html

mvn test

mvn clean package -DskipTests=true

```