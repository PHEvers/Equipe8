# AWS pessoal | Equipe 8

O ambiente usa `us-east-1`, uma conta pessoal validada pelo provider e um state independente. A primeira implantação prepara S3 privado e CloudFront para o Angular do Radar na raiz, o Flutter em `/flutter/` e a prévia Angular do GMUD em `/gmud/`.

## Revisar os planos pelo WSL

Use o Terraform 1.14.9, a partir da raiz do repositório. Confira o ID da conta no console e ajuste o valor esperado abaixo se necessário.

```bash
export AWS_PROFILE=default
export TF_VAR_aws_account_id=ID_DA_CONTA_PESSOAL
account=$(aws sts get-caller-identity --profile "$AWS_PROFILE" --query Account --output text)
test "$account" = "$TF_VAR_aws_account_id" || exit 1

terraform -chdir=devops/terraform/bootstrap/personal-state init -lockfile=readonly
terraform -chdir=devops/terraform/bootstrap/personal-state plan

# Em um clone novo, revise também o site antes de configurar o backend remoto.
terraform -chdir=devops/terraform/environments/personal init -lockfile=readonly
terraform -chdir=devops/terraform/environments/personal plan
```

Revise primeiro o plano do bucket de state. Depois de aprovado e criado, mantenha o state local desse bootstrap em armazenamento privado. Ele fica separado do state remoto do site.

Em um clone novo, configure o backend do site com o bucket criado pelo bootstrap. Os arquivos locais resultantes estão no `.gitignore`.

```bash
bootstrap=devops/terraform/bootstrap/personal-state
site=devops/terraform/environments/personal
bucket=$(terraform -chdir="$bootstrap" output -raw state_bucket)
test -n "$bucket" || exit 1
cp -n "$site/backend.tf.example" "$site/backend.tf"
if [ ! -e "$site/backend.local.hcl" ]; then
  sed "s/BUCKET-DE-STATE-DA-CONTA-PESSOAL/$bucket/" \
    "$site/backend.hcl.example" > "$site/backend.local.hcl"
fi
terraform -chdir="$site" init -backend-config=backend.local.hcl -lockfile=readonly
terraform -chdir="$site" plan
```

## Componentes e endereços

| Componente | Build ou projeto | Destino |
| --- | --- | --- |
| Radar Angular | `front/dist/radar/browser/` | Raiz do bucket do site |
| Flutter Web | `front/flutter/apps/radar_app/build/web/`, compilado com `--base-href /flutter/` | Prefixo `flutter/` |
| Prévia Angular GMUD | `frontend/dist/frontend/browser/`, compilado com `--base-href /gmud/` | Prefixo `gmud/` |

Use `terraform -chdir="$site" output` para identificar o bucket, o domínio HTTPS e a distribuição do ambiente. Gere os builds locais e publique o componente escolhido com `bash devops/scripts/deploy-personal-frontend.sh radar` ou `gmud` ou `flutter`. O script verifica a conta e a origem da distribuição, envia os assets primeiro e preserva os demais prefixos do bucket.

A publicação funcional do Flutter depende de uma API Dart pessoal e de um login configurado para esse ambiente. O GMUD completo depende do Spring Boot e do PostgreSQL, com as migrations Flyway validadas. Configure as origens das APIs antes de trocar os endpoints usados pelos clientes. A configuração estática deste diretório cobre os frontends.
