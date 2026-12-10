# DevOps | Radar de Iniciativas

Este guia registra a execução local, a validação dos PRs e o deploy do Angular da Equipe 8 em **Amazon S3 + CloudFront**.

## Ambientes

| Ambiente | Branch | Build Angular | Situação |
| --- | --- | --- | --- |
| Dev | `dev` | `development`, sem source maps no deploy | Publicado e validado em HTTPS |
| Produção | `main` | `production`, com hash nos arquivos | Infraestrutura AWS pendente |

- URL de Dev: https://d33qf9ypp0f32m.cloudfront.net/
- Região do bucket de Dev: `us-east-1`
- Bucket: `equipe8-radar-dev-phevers-2026`
- Distribuição: `equipe8-radar-dev`, ID `E2CY6G066HVH33`
- Documento inicial: `index.html`

O Angular gera arquivos estáticos em `front/dist/radar/browser/`. O S3 guarda os arquivos. O CloudFront lê os objetos usando OAC (*Origin Access Control*) e entrega a página por HTTPS. O bucket permanece privado, com bloqueio de acesso público.

## Rodar localmente

Na raiz do clone, com Docker Desktop/Compose disponível no terminal:

```bash
docker compose -f devops/compose.yaml config --quiet
docker compose -f devops/compose.yaml up --no-deps frontend
```

Abra http://localhost:4200. O Compose também define o serviço Java/Maven em `back/` e um proxy Angular para `/api/`. Rode os dois serviços juntos quando houver uma aplicação Spring Boot em `back/`. O S3 e o CloudFront hospedam o Angular. A API terá execução e publicação próprias.

## Reproduzir a infraestrutura de um ambiente

1. Crie um bucket S3 de propósito geral com nome único. Mantenha **Block all public access** habilitado e **Object Ownership** em **Bucket owner enforced**.
2. Crie uma distribuição CloudFront usando o endpoint regional do bucket como origem S3. Ative **Allow private S3 bucket access to CloudFront** para configurar o OAC. Confira a política do bucket: ela deve permitir `s3:GetObject` ao serviço CloudFront, com a condição `AWS:SourceArn` limitada ao ARN da distribuição correspondente.
3. Em **General → Edit**, defina **Default root object** como `index.html`, sem `/` inicial. Confirme os nomes do bucket e da distribuição antes de enviar o build.
4. Para Produção, repita com bucket, OAC e distribuição próprios. Use os valores desses recursos ao publicar a branch `main`.

O Dev publicado ficou em **Pay-as-you-go**, com cobrança conforme uso. O assistente de criação do plano Free tentou provisionar WAF e a conta do SENAC recusou `wafv2:CreateWebACL`. O Dev foi criado sem AWS WAF. Se o WAF for exigido para outro ambiente, solicite ao administrador uma Web ACL autorizada para associar à distribuição.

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

Para Produção, quando a infraestrutura estiver pronta, faça o checkout da `main` e rode `bash devops/scripts/deploy-frontend.sh prod BUCKET_PROD ID_DISTRIBUICAO_PROD REGIAO_S3` com os dados do ambiente.

Se fizer o upload pelo console, envie **o conteúdo** de `front/dist/radar/browser/` diretamente para a raiz do bucket. Depois confirme que a distribuição terminou de propagar e que a URL raiz exibe o nome do ambiente esperado.

## CI e diagnóstico

O GitHub Actions roda nos PRs para `dev` e `main`. Ele executa o smoke test, valida Java, Node e Compose e compila o Angular nas duas configurações.

Após um push para `dev` ou `main`, o CI compila o ambiente correspondente e disponibiliza um ZIP com os arquivos de `front/dist/radar/browser/`. O build de Dev é gerado sem source maps.

Para baixar o ZIP, abra **Actions → CI**, selecione a execução da branch e do commit desejados e procure **Artifacts** no resumo. O nome segue o formato `radar-angular-<branch>-<sha>`. Para enviar pelo console do S3, extraia o ZIP e envie os arquivos diretamente à raiz do bucket do ambiente correspondente.

A publicação na AWS continua manual, pelo script ou pelo console.

| Sintoma | O que conferir |
| --- | --- |
| `AccessDenied` em `/`, com `/index.html` funcionando | Confira `index.html` em **Default root object** e aguarde a propagação. |
| `AccessDenied` também em `/index.html` | Confira se o arquivo está na raiz e se a política OAC permite leitura à distribuição correta. |
| Tela antiga após novo upload | Confira se a invalidação terminou e abra a URL novamente. |
| Falha `wafv2:CreateWebACL` | Peça ao administrador para validar as permissões ou fornecer uma Web ACL autorizada. |

Referências: [Origem S3 privada e OAC](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/private-content-restricting-access-to-s3.html) · [Objeto raiz padrão](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/DefaultRootObject.html) · [Invalidar arquivos](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Invalidation.html).
