variable "prod_edge" {
  description = "Referencias existentes do CloudFront de Producao, fornecidas fora do Git."
  type = object({
    distribution_id = string
    api_domain      = string
    api_origin_id   = string
    vpc_origin_id   = string
    site_origin_id  = string
  })
}

locals {
  prod_site_domain = "${module.static_origin.bucket_name}.s3.us-east-1.amazonaws.com"
}

resource "aws_cloudfront_distribution" "site" {
  comment             = "Radar de Iniciativas - Producao"
  enabled             = true
  default_root_object = "index.html"
  http_version        = "http2"
  is_ipv6_enabled     = true
  price_class         = "PriceClass_All"

  origin {
    domain_name = var.prod_edge.api_domain
    origin_id   = var.prod_edge.api_origin_id

    vpc_origin_config {
      vpc_origin_id            = aws_cloudfront_vpc_origin.api.id
      origin_read_timeout      = 30
      origin_keepalive_timeout = 5
    }
  }

  origin {
    domain_name              = local.prod_site_domain
    origin_access_control_id = module.static_origin.origin_access_control_id
    origin_id                = var.prod_edge.site_origin_id
  }

  default_cache_behavior {
    allowed_methods        = ["GET", "HEAD"]
    cached_methods         = ["GET", "HEAD"]
    cache_policy_id        = "658327ea-f89d-4fab-a63d-7e88639e58f6"
    compress               = true
    target_origin_id       = var.prod_edge.site_origin_id
    viewer_protocol_policy = "redirect-to-https"
  }

  dynamic "ordered_cache_behavior" {
    for_each = ["/v1/*", "/health"]

    content {
      allowed_methods          = ["DELETE", "GET", "HEAD", "OPTIONS", "PATCH", "POST", "PUT"]
      cached_methods           = ["GET", "HEAD"]
      cache_policy_id          = "4135ea2d-6df8-44a3-9df3-4b5a84be39ad"
      compress                 = true
      origin_request_policy_id = "b689b0a8-53d0-40ab-baf2-68738e2966ac"
      path_pattern             = ordered_cache_behavior.value
      target_origin_id         = var.prod_edge.api_origin_id
      viewer_protocol_policy   = "https-only"
    }
  }

  restrictions {
    geo_restriction {
      restriction_type = "none"
    }
  }

  viewer_certificate {
    cloudfront_default_certificate = true
    minimum_protocol_version       = "TLSv1"
  }

  tags = {
    Name = "equipe8-radar-prod"
  }

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_s3_bucket_policy" "site" {
  bucket = module.static_origin.bucket_name
  policy = jsonencode({
    Version = "2008-10-17"
    Id      = "PolicyForCloudFrontPrivateContent"
    Statement = [{
      Sid       = "AllowCloudFrontServicePrincipal"
      Effect    = "Allow"
      Principal = { Service = "cloudfront.amazonaws.com" }
      Action    = "s3:GetObject"
      Resource  = "arn:aws:s3:::${module.static_origin.bucket_name}/*"
      Condition = {
        ArnLike = { "AWS:SourceArn" = aws_cloudfront_distribution.site.arn }
      }
    }]
  })

  lifecycle {
    prevent_destroy = true
  }
}
