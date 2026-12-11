# DevOps | Radar de Iniciativas

Este guia registra a execução local, a validação dos PRs e o deploy do Radar da Equipe 8 na AWS.

## Ambientes

| Ambiente | Branch | Radar Flutter | Angular | Saúde da API Dart |
| --- | --- | --- | --- | --- |
| Dev | `dev` | [Radar Flutter Dev](https://d33qf9ypp0f32m.cloudfront.net/flutter/index.html) | [Angular Dev](https://d33qf9ypp0f32m.cloudfront.net/) | [Health check Dev](https://d33qf9ypp0f32m.cloudfront.net/health) |
| Produção | `main` | [Radar Flutter Produção](https://d2yrtje8uw8udx.cloudfront.net/flutter/index.html) | [Angular Produção](https://d2yrtje8uw8udx.cloudfront.net/) | [Health check Produção](https://d2yrtje8uw8udx.cloudfront.net/health) |

O Angular usa `development` sem source maps em Dev e `production` com hash nos arquivos em Produção.

| Ambiente | Bucket S3 (`us-east-1`) | Distribuição CloudFront | ID da distribuição |
| --- | --- | --- | --- |
| Dev | `equipe8-radar-dev-phevers-2026` | `equipe8-radar-dev` | `E2CY6G066HVH33` |
| Produção | `equipe8-radar-prod-phevers-2026` | `equipe8-radar-prod` | `E17J56VABBH8ZE` |

O GitHub Actions compila o Angular e disponibiliza o conteúdo de `front/dist/radar/browser/` em um ZIP. Na publicação manual, os arquivos vão para a raiz do bucket correspondente. Cada distribuição CloudFront entrega o frontend por HTTPS e lê o bucket privado via OAC (*Origin Access Control*). O objeto raiz de ambas é `index.html`.

A raiz da distribuição serve o Angular. O Flutter Web fica em `/flutter/index.html`. O CloudFront encaminha `/health` e `/v1/*` para a API Dart, que roda em EC2. Em Produção, a EC2 é uma origem privada, sem IP público.

## Rodar localmente

Na raiz do clone, com Docker Desktop/Compose disponível no terminal:

```bash
docker compose -f devops/compose.yaml config --quiet
docker compose -f devops/compose.yaml up --no-deps frontend
```

Abra http://localhost:4200 para ver o Radar. Para rodar o Angular GMUD em `frontend/` junto com o Spring Boot em `backend/` e o PostgreSQL, use o [Compose da raiz do repositório](../README.md#preparar-com-docker-compose). O ambiente local do Flutter e da API Dart está detalhado no [guia do Flutter](../front/flutter/README.md).

## Adoção do Terraform

O [guia Terraform](terraform/README.md) registra o inventário da AWS, a fundação e a ordem de importação. O procedimento histórico abaixo registra como os ambientes foram criados.

## Reproduzir a infraestrutura de um ambiente

1. Crie um bucket S3 de propósito geral com nome único. Mantenha **Block all public access** habilitado e **Object Ownership** em **Bucket owner enforced**.
2. Crie uma distribuição CloudFront usando o endpoint regional do bucket como origem S3. Ative **Allow private S3 bucket access to CloudFront** para configurar o OAC. Confira a política do bucket: ela deve permitir `s3:GetObject` ao serviço CloudFront, com a condição `AWS:SourceArn` limitada ao ARN da distribuição correspondente.
3. Em **General → Edit**, defina **Default root object** como `index.html`, sem `/` inicial. Confirme os nomes do bucket e da distribuição antes de enviar o build.
4. Para Produção, repita com bucket, OAC e distribuição próprios. Use os valores desses recursos ao publicar a branch `main`.

As duas distribuições usam **Pay-as-you-go**, com cobrança conforme uso, e foram criadas sem AWS WAF. Na tentativa de criar Dev com o plano Free, a conta do SENAC recusou `wafv2:CreateWebACL`. Se o WAF for exigido para outro ambiente, solicite ao administrador uma Web ACL autorizada para associar à distribuição.

## Publicar uma versão

No WSL/Linux, use Node.js 24 compatível com o Angular do projeto e AWS CLI autenticada na conta de destino. O perfil precisa ler a configuração da distribuição, listar e gravar objetos no bucket e criar uma invalidação no CloudFront. Confira o perfil antes do deploy:

```bash
aws sts get-caller-identity
```

Na raiz de um clone atualizado, publique Dev:

```bash
git switch dev
git pull --ff-only
bash devops/scripts/deploy-frontend.sh dev equipe8-radar-dev-phevers-2026 E2CY6G066HVH33 us-east-1
```

O script confere se a primeira origem da distribuição corresponde ao bucket, instala as dependências com `npm ci` e compila o ambiente selecionado. Depois envia os assets, envia `index.html` com `Cache-Control: no-cache` e solicita uma invalidação. Os objetos que ficaram de builds anteriores são preservados.

Para publicar em Produção, use a branch `main` e os recursos desse ambiente.

```bash
git switch main
git pull --ff-only
bash devops/scripts/deploy-frontend.sh prod equipe8-radar-prod-phevers-2026 E17J56VABBH8ZE us-east-1
```

### Publicar pelo console da AWS usando o artefato do CI

1. Em **Actions → CI**, abra uma execução bem-sucedida do evento `push` na branch do ambiente e confira o SHA do commit. Baixe `radar-angular-<branch>-<sha>` na seção **Artifacts**.
2. Extraia o ZIP. Na raiz do bucket S3 correspondente, envie o JavaScript, o CSS e os demais assets primeiro. Depois envie `index.html` na mesma raiz e configure o metadado `Cache-Control` como `no-cache` para esse arquivo.
3. No CloudFront, selecione a distribuição do mesmo ambiente, crie uma invalidação para `/*` e aguarde a conclusão.
4. Abra a URL HTTPS em uma janela anônima e confira o nome do ambiente. Registre o SHA publicado e a execução do GitHub Actions usada para gerar o ZIP.

## CI e diagnóstico

O GitHub Actions roda nos PRs para `dev` e `main`. Ele executa o smoke test, valida Java, Node e Compose e compila o Angular nas duas configurações.

Após um push para `dev` ou `main`, o CI disponibiliza um ZIP com os arquivos de `front/dist/radar/browser/` para publicação do Radar e outro ZIP `gmud-angular-preview-<branch>-<sha>` para testes do novo Angular. Os builds de Dev são gerados sem source maps.

O ZIP segue o formato `radar-angular-<branch>-<sha>`. Há execuções bem-sucedidas com artefatos para [Dev](https://github.com/PHEvers/Equipe8/actions/runs/48682949963) e [Produção](https://github.com/PHEvers/Equipe8/actions/runs/48683067267).

| Sintoma | O que conferir |
| --- | --- |
| `AccessDenied` em `/`, com `/index.html` funcionando | Confira `index.html` em **Default root object** e aguarde a propagação. |
| `AccessDenied` também em `/index.html` | Confira se o arquivo está na raiz e se a política OAC permite leitura à distribuição correta. |
| Tela antiga após novo upload | Confira se a invalidação terminou e abra a URL novamente. |
| Falha `wafv2:CreateWebACL` | Peça ao administrador para validar as permissões ou fornecer uma Web ACL autorizada. |

Referências: [Origem S3 privada e OAC](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/private-content-restricting-access-to-s3.html) · [Objeto raiz padrão](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/DefaultRootObject.html) · [Invalidar arquivos](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Invalidation.html).
