# Copie apenas em um clone restrito para gerar a configuração do segundo lote de Dev.
# Confira o plano salvo com check-dev-plan.py import-edge antes de aplicar.
import {
  to = aws_cloudfront_distribution.site
  id = "E2CY6G066HVH33"
}

import {
  to = aws_s3_bucket_policy.site
  id = "equipe8-radar-dev-phevers-2026"
}
