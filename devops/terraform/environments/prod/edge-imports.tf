# Segundo lote de Producao. A origem VPC existente e referenciada pela distribuicao.
import {
  to = aws_cloudfront_distribution.site
  id = var.prod_edge.distribution_id
}

import {
  to = aws_s3_bucket_policy.site
  id = var.prod_static_origin.bucket_name
}
