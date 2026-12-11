# CONTRIBUTING.md

# Guia de Contribuição

Este documento estabelece as diretrizes de contribuição do projeto, padronizando mensagens de commit, nomenclatura de branches, Pull Requests e fluxo de trabalho para manter a organização do repositório e facilitar revisões em equipe.

---

## 1. Padrão de Commits (Conventional Commits 1.0.0)

### Estrutura
```text
<tipo>(<escopo>): <descrição curta>

<descrição detalhada>
```

* **Tipo:** natureza da alteração (`feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`).
* **Escopo:** módulo ou componente afetado (opcional).
* **Descrição curta:** resumo objetivo da mudança.
* **Descrição detalhada:** contexto e impacto da alteração (opcional, recomendado para mudanças complexas).

### Tipos principais
| Tipo | Finalidade | Exemplo |
|---|---|---|
| `feat` | Nova funcionalidade | `feat(receitas): implementar cadastro de receitas médicas` |
| `fix` | Correção de erro | `fix(security): corrigir validação de permissões` |
| `docs` | Documentação | `docs: adicionar documentação README` |
| `style` | Formatação e estilo | `style: padronizar formatação das classes Java` |
| `refactor` | Refatoração sem alterar comportamento | `refactor: reorganizar estrutura de pacotes` |
| `perf` | Melhoria de desempenho | `perf: otimizar processamento de receitas` |
| `test` | Testes automatizados | `test(receitas): adicionar testes unitários para validação` |
| `build` | Build e dependências | `build: atualizar dependências do Spring Boot` |
| `ci` | Integração contínua | `ci: configurar GitHub Actions` |
| `chore` | Manutenção e configuração | `chore: configurar variáveis de ambiente` |
| `revert` | Reversão de commit | `revert: reverter implementação do cadastro de receitas` |

---

## 2. Branches e Nomenclatura

### Branches principais
* `main`: versão estável e principal.
* `develop`: integração contínua de mudanças em desenvolvimento (quando adotada; caso contrário, as branches partem da `main` e retornam para ela via PR).

### Formato e regras
```text
<tipo>/<descricao>
```
* Prefixos comuns: `feature/`, `bugfix/`, `hotfix/`, `docs/`, `refactor/`, `test/`, `chore/`, `ci/`, `build/`, `perf/`.
* Usar **letras minúsculas** e separar palavras com **hífen (`-`)**.
* Não usar espaços, acentos, caracteres especiais ou nomes genéricos (`teste`, `ajustes`, `branch1`).
* Criar uma branch específica por tarefa, funcionalidade ou correção.

Exemplos válidos:
```text
feature/cadastro-receitas
feature/deteccao-fraudes
bugfix/validacao-receitas
hotfix/correcao-autenticacao
docs/atualizar-readme
test/receitas-service
```

---

## 3. Fluxo de Desenvolvimento e Pull Requests

1. Atualize a branch base (`git switch develop` e `git pull origin develop`).
2. Crie uma branch de trabalho (`git switch -c feature/deteccao-fraudes`).
3. Implemente as alterações e execute os testes locais.
4. Faça o commit seguindo o padrão (`git add .` e `git commit -m "feat(fraudes): implementar detecção de fraudes em receitas"`).
5. Envie a branch ao repositório remoto (`git push -u origin feature/deteccao-fraudes`).
6. Abra um **Pull Request** com título padronizado, resumo das alterações, checklist de testes/tipo de alteração e solicitação de revisão.

### Modelo de descrição de PR
```markdown
## Descrição
Resumo objetivo da implementação ou correção.

## Alterações realizadas
- Alteração 1
- Alteração 2

## Testes realizados
- [x] Testes unitários
- [x] Testes de integração
- [ ] Revisão de código

## Tipo de alteração
- [x] Nova funcionalidade
- [ ] Correção de erro
- [ ] Documentação
- [ ] Refatoração
- [ ] Testes
```

---

## 4. Boas Práticas

* Não commitar diretamente na `main`.
* Manter commits pequenos, focados e sem misturar temas distintos.
* Rodar testes e resolver conflitos antes do merge.
* **Nunca** enviar senhas, tokens, chaves de API ou credenciais para o repositório.
* Respeitar regras de proteção de branches e exigir revisão da equipe.

---

## 5. Referências

* [Conventional Commits 1.0.0](https://www.conventionalcommits.org/pt-br/v1.0.0/)
* [Git Documentation](https://git-scm.com/doc)
* [GitHub Flow](https://docs.github.com/en/get-started/using-github/github-flow)
* [GitHub Pull Requests](https://docs.github.com/en/pull-requests)
* [GitHub Branches](https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/proposing-changes-to-your-work-with-pull-requests/about-branches)

*Contribua com organização, qualidade, colaboração e segurança.*