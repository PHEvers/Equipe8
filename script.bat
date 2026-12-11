cls

rmdir /s /q ".git"

git init
git branch -M main
git remote add origin https://github.com/maratona-dev/maratona-final.git

git add .gitignore
git commit -m "chore: configure Git ignore rules"

git add script.bat .env.example CODE_REVIEW.md CONTRIBUTING.md LICENSE README.md ambiente.cmd docker-compose.yml
git commit -m "chore: add project documentation and infrastructure configuration"

git add backend/
git commit -m "feat(backend): initialize Java 25 and Spring Boot 4.1.1 application"

git add frontend/
git commit -m "feat(frontend): initialize Angular 22 application"

git add newman/ .github/
git commit -m "ci: configure GitHub Actions and Newman API testing"

git add ui-ux/
git commit -m "feat(ui-ux): add design system and color palette resources"

git add pitch_deck/
git commit -m "docs: add NOVACODE pitch deck and presentation documents"


git add backend/src/main/java/com/novacode/gmud/model/
git commit -m "feat(gmud): implement domain entities and business models"

git add backend/src/main/java/com/novacode/gmud/repository/
git commit -m "feat(gmud): implement Spring Data JPA repositories"


git add backend/src/main/resources/db/migration/V1__create_schema.sql
git commit -m "feat(database): create GMUD relational schema and constraints"


git add backend/src/main/resources/db/migration/V2__insert_scenarios.sql
git commit -m "feat(database): add initial roles permissions and seed data"


git add backend/src/main/resources/application.properties
git commit -m "chore(backend): configure GMUD application properties"


#REM  git restore --staged .

git add README.md
git commit -m "docs(gmud): document project architecture and configuration"

git add backend/src/main/java/com/novacode/gmud/dto/request/
git commit -m "feat(gmud): add request DTOs for API input validation"

git add backend/src/main/java/com/novacode/gmud/dto/response/
git commit -m "feat(gmud): add response DTOs for API data transfer"

git add backend/src/main/java/com/novacode/gmud/mapper/
git commit -m "feat(gmud): implement entity and DTO mappers"

git add backend/src/main/java/com/novacode/gmud/model/TimesheetItem.java
git commit -m "fix(gmud): update timesheet item domain model"

git add script.bat
git commit -m "chore: update project automation script"


git push origin -u main --force