variable "prod_static_origin" {
  description = "Identificadores revisados da origem S3 de Producao, fornecidos fora do Git."
  type = object({
    bucket_name     = string
    oac_id          = string
    oac_name        = string
    oac_description = string
  })
}

module "static_origin" {
  source = "../../modules/static-origin"

  bucket_name     = var.prod_static_origin.bucket_name
  oac_name        = var.prod_static_origin.oac_name
  oac_description = var.prod_static_origin.oac_description
}
