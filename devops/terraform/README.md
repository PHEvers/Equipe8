# Terraform | Radar da Equipe 8

A adoção começa em Dev e mantém Angular, Flutter e a API Dart nos endereços atuais. O Terraform será a fonte de configuração da infraestrutura depois que cada lote estiver sob gerenciamento e reconciliado. A publicação de builds continua no fluxo de release descrito no [guia de DevOps](../README.md).

## 1. Inventário verificado em 11/12/2026

A AWS CLI autenticou via STS no CloudShell da conta SENAC, em `us-east-1`. Foram testadas leituras selecionadas de CloudFront, S3, EC2, EBS, VPC, IAM e OpenID Connect. O inventário abaixo usa os vínculos de cada distribuição. O escopo é o Radar, em uma conta compartilhada. Os seis endpoints públicos do [guia de DevOps](../README.md#ambientes) retornaram HTTP 200 antes da importação.

| Recurso | Dev | Produção | Tratamento |
| --- | --- | --- | --- |
| CloudFront | `E2CY6G066HVH33` | `E17J56VABBH8ZE` | Distribuições implantadas e exclusivas do Radar. Raiz `index.html`. Registrar configurações integrais e referências antes de importar. |
| S3 | `equipe8-radar-dev-phevers-2026` | `equipe8-radar-prod-phevers-2026` | Buckets privados, quatro bloqueios de acesso público ativos, `BucketOwnerEnforced`, SSE-S3, versionamento ausente. Política concede `s3:GetObject` ao CloudFront para o ARN da distribuição de cada ambiente. |
| OAC | `E1A48WR1XI8MSG` | `E2GSN2G297UARB` | Exclusivo por distribuição, S3, assinatura sempre via SigV4. |
| API Dart em EC2 | `t3.micro`, DNS público, HTTP 8080 | `t3.micro`, sem IP público, HTTP 8080 pela VPC Origin | Ambas estavam em execução. As duas distribuições encaminham `/health` e `/v1/*` à API. Nenhum Elastic IP associado às duas instâncias foi encontrado. |
| VPC Origin | Origem customizada HTTP | VPC Origin implantada, apontando para a EC2 | Importar a origem privada só no ciclo de Produção. Preservar o grupo criado pelo CloudFront como referência. |
| EBS raiz | `gp3`, 8 GiB, sem criptografia | `gp3`, 12 GiB, criptografado | Importar a configuração do disco raiz junto da instância. Mapear anexos adicionais antes de representá-los separadamente. A criptografia de Dev requer mudança planejada. |
| VPC e subnet | `equipe8-radar-dev-vpc`, `10.58.0.0/24`, subnet `10.58.0.0/28` | `equipe8-radar-prod-vpc`, `10.59.0.0/24`, subnet `10.59.0.0/27` | VPCs próprias e uma subnet observada em `us-east-1a` em cada ambiente. Atribuição automática de IP público desativada em ambas. |
| Rotas e IGW | Tabela principal com rota local. Tabela associada à subnet com rota local e default para IGW. | Tabela principal e tabela associada com rotas locais. IGW anexado, sem rota default observada para a subnet. | Preservar a diferença entre as redes. Identificar associação, rota e tabela principal antes de definir seus endereços Terraform. |
| Security Groups | SG da API permite TCP 8080 a partir da prefix list gerenciada do CloudFront. | SG da API permite TCP 8080 a partir do `CloudFront-VPCOrigins-Service-SG`. | SGs da API por ambiente. Tratar prefix list, SG gerenciado pelo CloudFront e SGs default como referências fora do lote. |
| IAM | Instância sem instance profile | Instância sem instance profile | O provedor OIDC `token.actions.githubusercontent.com` existe na conta e é compartilhado. A consulta por nome não encontrou role com `Equipe8` ou `equipe8`. A confiança necessária para este repo ainda precisa ser verificada com o administrador. |

A negativa de `wafv2:CreateWebACL` está documentada no [guia anterior](../README.md#reproduzir-a-infraestrutura-de-um-ambiente). O acesso de leitura atual não confirma permissão para criar IAM, buckets, bloqueios de state ou outros recursos. Provedor OIDC da conta, políticas gerenciadas e recursos que atendem outras equipes ficam fora do state. Confirme titularidade de qualquer vínculo adicional antes de declarar um recurso.

As distribuições usam o certificado padrão do CloudFront, sem aliases, WAF, logging padrão, CloudFront Functions ou Lambda@Edge associados. As políticas de cache e de requisição de origem existentes são dependências do próximo lote. Preserve seus IDs, valide propriedade e reutilize políticas gerenciadas por referência.

A cadeia pública é **CloudFront → OAC → S3** para frontend e **CloudFront → EC2** para a API de Dev. Em Produção, a cadeia da API é **CloudFront → VPC Origin → ENI/SG do serviço → SG da EC2 → Dart**. A EC2 depende de subnet, rotas, SG e EBS. Obtenha IDs internos, tags e a configuração detalhada no CloudShell com `get-distribution-config`, `get-vpc-origin`, `describe-instances`, `describe-volumes`, `describe-subnets`, `describe-route-tables` e `describe-security-groups`, limitando as consultas às origens acima. Guarde o resultado bruto em área restrita.

## 2. Fundação

- `environments/dev` reúne provider, imports e outputs do primeiro lote. `environments/prod` é a raiz independente reservada para a etapa seguinte.
- `modules/static-origin` representa o bucket, o bloqueio público, a propriedade dos objetos e o OAC. O provider usa uma lista de contas permitidas. Preencha o ID autorizado pelo canal interno como `TF_VAR_aws_account_id`.
- Terraform `1.14.9` no CI, linha `1.14.x` no código e AWS provider `6.39.x` com lockfile por raiz. Faça upgrades em PRs separados.

O state remoto usará um bucket S3 aprovado e dedicado a state, com bloqueio público, versionamento, criptografia no bucket, TLS, acesso mínimo e `use_lockfile = true`. Os objetos são `equipe8/dev/terraform.tfstate` e `equipe8/prod/terraform.tfstate`. As funções IAM devem ter acesso restrito às respectivas chaves. Uma role de plan precisa de leitura do state e de leitura, criação e exclusão apenas do lockfile `.tflock` daquele ambiente. Uma role separada de operação pode escrever no state, mediante aprovação. O versionamento dá base para recuperar versões do state. O bucket de state é inicializado separadamente após confirmação de titularidade, permissões e custos, usando os exemplos `backend.tf.example` e `backend.hcl.example`. Jamais use os buckets de frontend ligados ao CloudFront para guardar state ou planos.

## 3. Importar Dev por lotes

O plano do primeiro lote foi testado no CloudShell com AWS CLI autenticada e backend local temporário. A primeira prévia propôs mudar a descrição do OAC e foi rejeitada pelo verificador. Após reproduzir a descrição atual no HCL, a segunda prévia passou com **4 importações, 0 adições, 0 alterações e 0 destruições**. O resultado é anterior à importação. Nenhum state foi gravado e os planos temporários foram removidos.

1. Revise o escopo e use primeiro um clone isolado com backend local descartável, sem state prévio. Confira a conta com `aws sts get-caller-identity` e configure `TF_VAR_aws_account_id` na sessão, sem credenciais no Git.
2. No primeiro lote o plano deve exibir **4 importações, 0 adições, 0 alterações e 0 destruições**. Tags, descrição de OAC ou qualquer configuração divergente são reconciliadas no HCL com base na leitura real. Qualquer mudança além da importação bloqueia o avanço.
3. Depois de aprovar e preparar o backend remoto, inicialize com `terraform init -backend-config=backend.local.hcl`, gere o plano outra vez e apresente-o para aprovação em sessão restrita. O operador aplica manualmente somente o plano salvo e revisado. Sessões de revisão concorrentes usam o lock de Dev. Sem autorização, pare após o plano.
4. Depois da importação, gere um novo plano sem `-target` nem `-refresh=false`. Exija código de saída 0, rode o teste de endpoints em Dev e valide login e leituras no aplicativo com uma conta de teste.
5. O segundo lote parte de `imports-next.tf.example`. Em um clone descartável, copie o exemplo para `imports-next.tf` e use `terraform plan -generate-config-out=generated-dev.tf`. Use a saída para revisar distribuição, policy e criptografia em ambiente restrito. Remova campos calculados e reconcilie atributos, regras de cache, ordem de behaviors, status de implantação e dependências. Depois mova a configuração revisada para endereços estáveis e atualize o verificador para o novo lote.
6. Modele a rede e a API depois de conferir AMI, metadata options, anexos EBS, perfis, regras e rota associada. A API de Dev depende do endereço público atual e pode quebrar se a EC2 ou a origem mudar. Evite gerenciar o EBS raiz duas vezes. Use recursos para rede dedicada e data sources ou variáveis para dependências compartilhadas. Só abra o ciclo de Produção após importar a infraestrutura Dev acordada e obter plano vazio e smoke test bem-sucedido.

Comandos para revisar o lote inicial sem gravar em AWS. Use Bash com AWS CLI, Terraform e Python 3 em ambiente restrito.

```bash
cd devops/terraform/environments/dev
terraform init -backend=false -lockfile=readonly
terraform validate
umask 077
terraform plan -out=dev.tfplan
terraform show -json dev.tfplan | python3 ../../check-dev-plan.py import
```

O arquivo de plano contém dados sensíveis. Restrinja as permissões, evite artefatos e logs de CI e remova o arquivo após a revisão. O Terraform pode reportar leitura bem-sucedida sem que uma aplicação seja autorizada. Depois da importação, use o mesmo verificador com `drift` sobre um plano novo.

## 4. Automação e drift

O workflow executa `fmt` e `validate` em PRs que tocam Terraform e em pushes da branch de preparação. Para habilitar o plan manual após revisão e integração do workflow, crie o GitHub Environment `terraform-dev-plan`, restrinja-o à branch padrão e configure `TF_AWS_ACCOUNT_ID`, `TF_STATE_BUCKET`, `TF_DEV_PLAN_ROLE_ARN` e `TF_DEV_PLAN_ENABLED=true` como variáveis do repositório. A confiança OIDC deve exigir audiência `sts.amazonaws.com` e sujeito `repo:PHEvers/Equipe8:environment:terraform-dev-plan`. A role deve ler somente os recursos e o state que a fase precisa. Verifique permissões e restrições do SENAC antes de habilitar.

Habilite `TF_DEV_DRIFT_ENABLED=true` depois do primeiro plano vazio com state remoto. O job semanal falha quando detecta diferenças e exibe somente resultado resumido. Use proteção por branch no ambiente de plan e, se ativar revisores nele, as verificações agendadas aguardarão aprovação. Mantenha aprovação humana obrigatória para o operador de apply. O workflow atual não oferece execução de `apply`.

## Evolução

Reserve módulos por responsabilidade conforme a arquitetura for aprovada. Use uma rede com entradas explícitas para EC2 ou Lambda, um módulo de dados para PostgreSQL e backups, um módulo de exposição para API Gateway e um de observabilidade para CloudWatch, Grafana e custos. Integre segredos por referência, sem valores em Git ou no state. Mantenha a API Dart como caminho existente enquanto o backend Java é testado em Dev, com rota e configuração próprias. Nesta fase esses serviços estão apenas planejados.

[Backend S3 e locking](https://developer.hashicorp.com/terraform/language/backend/s3) · [Importação declarativa](https://developer.hashicorp.com/terraform/language/import) · [OIDC GitHub Actions na AWS](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create_for-idp_oidc.html)
