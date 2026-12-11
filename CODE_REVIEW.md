# CODE_REVIEW.md

# Guia de Code Review, Padrões e Qualidade de Software

**Projeto:** Java + Spring Boot + Angular 22  
**Equipe:** 6 desenvolvedores  
**Repositório:** GitHub  
**CI/CD:** GitHub Actions  
**Backend:** Java + Spring Boot + Maven  
**Frontend:** Angular 22 + TypeScript  
**Banco de dados:** PostgreSQL  
**Testes Backend:** JUnit + Mockito + AssertJ  
**Cobertura mínima:** 80% – JaCoCo  
**Idioma do código:** Inglês (recomendado)  
**Idioma da documentação:** Português  

---

Este documento estabelece as diretrizes obrigatórias de desenvolvimento, organização, testes, revisão e integração de código. O objetivo é garantir legibilidade, segurança, manutenção e boas práticas em equipe.

**Regra principal:** nenhum código será integrado à branch principal sem passar pelo processo completo de revisão, testes e aprovação.

## 1. Regras Obrigatórias e Participação da Equipe

* **Fluxo fechado:** nenhum integrante deve enviar código diretamente para `main`. Toda demanda deve ser feita em uma branch específica e submetida via Pull Request (PR).
* **Participação da equipe (6 integrantes):** o autor implementa e realiza sua autorrevisão; pelo menos **3 outros desenvolvedores** atuam como revisores técnicos obrigatórios (garantindo agilidade sem perder rigor técnico, com rodízio entre todos os membros).
* **Critérios de merge:** exige-se no mínimo 3 aprovações formais dos revisores, todos os comentários resolvidos, testes automatizados aprovados e pipeline do GitHub Actions concluído com sucesso.
* **Proteção da branch `main`:** configurar obrigatoriedade de PR, mínimo de 3 aprovações, descarte de aprovações desatualizadas, checks de status obrigatórios, branch atualizada, bloqueio de *force push* e resolução de conversas.

## 2. Clean Code e Princípios SOLID

### Clean Code

* Escrever código simples, legível, sem duplicação e sem trechos mortos ou comentados.
* **Nomenclatura clara:** usar nomes descritivos em inglês (`camelCase` para variáveis/métodos usando verbos para ações e prefixos booleanos como `is`/`has`; `PascalCase` para classes/interfaces). Evitar nomes genéricos (`x`, `lista`, `process()`, `Helper`, `Utils`) e valores mágicos.
* **Tratamento de erros:** nunca ignorar exceções ou expor detalhes internos sensíveis. Utilizar `@RestControllerAdvice` no backend, retornar mensagens claras e códigos HTTP apropriados.

### Princípios SOLID

* **S (Single Responsibility):** cada classe ou função deve ter uma única responsabilidade bem definida.
* **O (Open/Closed):** permitir extensão de comportamento sem modificar constantemente o código existente.
* **L (Liskov Substitution):** implementações devem respeitar o contrato esperado de suas abstrações base.
* **I (Interface Segregation):** preferir contratos pequenos e específicos em vez de interfaces inchadas.
* **D (Dependency Inversion):** depender de abstrações e utilizar injeção de dependências (preferencialmente via construtor no Spring Boot).

## 3. Arquitetura, Testes e Segurança

### Separação de Responsabilidades

* **Backend (Java + Spring Boot):**
  * **Controllers:** recebem requisições HTTP, validam DTOs de entrada e retornam respostas padronizadas, sem regras de negócio ou acesso direto ao banco.
  * **Services:** concentram as regras de negócio, transações e exceções de domínio, isolados da camada HTTP.
  * **Repositories:** gerenciam consultas e persistência via Spring Data JPA sem conter regras de negócio, evitando problemas de *N+1 queries* e utilizando paginação quando necessário.
* **Frontend (Angular 22 + TypeScript):**
  * Separar componentes, serviços, modelos e rotas (`core/`, `shared/`, `features/`).
  * Evitar o tipo `any`, centralizar chamadas HTTP nos services, tratar estados de carregamento/erro e respeitar os contratos da API REST.
* **Banco de Dados (PostgreSQL):**
  * Manter nomes claros, chaves primárias/estrangeiras íntegras, índices adequados e scripts de migração versionados (ex.: Flyway) sem alterar migrações já aplicadas.

### Testes Automatizados

* Nenhuma funcionalidade está concluída sem testes automatizados (unitários e de integração).
* **Backend:** utilizar **JUnit + Mockito + AssertJ**, nomeando testes pelo cenário e comportamento esperado (ex.: `shouldRegisterPatientSuccessfully`) e seguindo o padrão **Arrange, Act, Assert (AAA)**.
* **Frontend:** validar componentes, serviços, formulários, validações e fluxos de erro, além de garantir aprovação do `lint` e `build`.
* **Cenários:** cobrir fluxo de sucesso, dados inválidos ou ausentes, registros inexistentes/duplicados e falhas externas.
* **Cobertura mínima:** manter pelo menos **80%** de cobertura real aferida pelo **JaCoCo** (`mvn clean verify`), sem criar testes artificiais apenas para atingir a métrica.

### Segurança (Bloqueador de Merge)

* **Nunca** versionar senhas, tokens, chaves de API ou arquivos `.env`.
* Validar todas as entradas, proteger endpoints com autenticação/autorização adequadas, prevenir SQL Injection, configurar CORS corretamente e omitir dados sensíveis dos logs.

## 4. Processo de Revisão e Classificação de Problemas

### Fluxo de Aprovação

1. **Desenvolvimento:** criar branch a partir da base (`main` ou `develop`) e implementar com commits organizados no padrão Conventional Commits.
2. **Autorrevisão:** rodar testes localmente (`mvn clean verify` e testes/build do Angular), verificar qualidade e preencher o checklist do PR.
3. **Pull Request:** abrir PR com título claro, objetivo, alterações realizadas, testes executados e riscos.
4. **Revisão Técnica:** ao menos 3 colegas analisam arquitetura, SOLID, nomenclatura, segurança e testes.
5. **Correções e CI/CD:** ajustar apontamentos, obter nova validação dos revisores e confirmar sucesso no GitHub Actions antes do merge.

### Como Comentar e Priorizar

* Fazer comentários técnicos, educados e objetivos (focados no código, nunca na pessoa).
* Classificar apontamentos por impacto:
  * **P0 – Critical:** vulnerabilidade grave ou perda de dados *(Bloqueia PR)*.
  * **P1 – High:** regra de negócio incorreta ou falha funcional *(Bloqueia PR)*.
  * **P2 – Medium:** problema de arquitetura ou qualidade *(Corrigir antes de aprovar)*.
  * **P3 – Low:** legibilidade, nomenclatura ou organização *(Corrigir antes de aprovar)*.

## 5. Checklists Obrigatórios

### Checklist do Autor (Antes de abrir o PR)

* [ ] Entendo completamente o código implementado e removi trechos não utilizados.
* [ ] Nomes de variáveis, métodos e classes são claros e seguem o padrão em inglês.
* [ ] Responsabilidades estão bem separadas (Clean Code e SOLID aplicados).
* [ ] Não há credenciais, tokens ou dados sensíveis expostos.
* [ ] Testes automatizados (cenários positivos e negativos) implementados e aprovados localmente.
* [ ] Cobertura mínima de 80% no JaCoCo atingida e build/lint do frontend aprovados.
* [ ] Branch correta, commits organizados e descrição do PR completa.

### Checklist dos Revisores (Mínimo de 3 integrantes)

* [ ] Compreendi o objetivo do PR e validei se a solução resolve o problema.
* [ ] Verifiquei nomenclaturas, legibilidade, Clean Code e princípios SOLID.
* [ ] Avaliei a separação de camadas e a integração entre Angular e Spring Boot.
* [ ] Verifiquei possíveis falhas de segurança e tratamento de exceções.
* [ ] Analisei a qualidade e a cobertura dos testes automatizados.
* [ ] Confirmei a aprovação de todas as etapas do pipeline no GitHub Actions.
* [ ] Todos os comentários e dúvidas foram resolvidos antes da aprovação.

## 6. Cultura de Qualidade

* Não aprovar código sem compreendê-lo totalmente.
* Priorizar qualidade e manutenibilidade em vez de pressa na entrega.
* Compartilhar conhecimento, aceitar sugestões de melhoria e assumir responsabilidade coletiva pelo código entregue.