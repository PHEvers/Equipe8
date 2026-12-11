# Primeiro lote de Producao. Use o backend e a chave de state de prod.
import {
  to = module.static_origin.aws_s3_bucket.this
  id = var.prod_static_origin.bucket_name
}

import {
  to = module.static_origin.aws_s3_bucket_public_access_block.this
  id = var.prod_static_origin.bucket_name
}

import {
  to = module.static_origin.aws_s3_bucket_ownership_controls.this
  id = var.prod_static_origin.bucket_name
}

import {
  to = module.static_origin.aws_cloudfront_origin_access_control.this
  id = var.prod_static_origin.oac_id
}
