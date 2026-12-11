module "static_origin" {
  source = "../../modules/static-origin"

  bucket_name     = "equipe8-radar-dev-phevers-2026"
  oac_name        = "oac-equipe8-radar-dev-phevers-2026.s3.us-east-1.amaz-mxguncq5fe8"
  oac_description = "Created by CloudFront"
}
