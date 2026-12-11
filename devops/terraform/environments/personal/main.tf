module "static_origin" {
  source = "../../modules/static-origin"

  bucket_name     = "equipe8-radar-pessoal-${var.aws_account_id}"
  oac_name        = "equipe8-radar-pessoal"
  oac_description = "Acesso CloudFront ao site da conta pessoal"
}

locals {
  website_origin = "equipe8-site-pessoal"
  bucket_domain  = "${module.static_origin.bucket_name}.s3.us-east-1.amazonaws.com"
}

resource "aws_cloudfront_function" "index" {
  name    = "equipe8-pessoal-index"
  runtime = "cloudfront-js-2.0"
  publish = true
  code    = file("${path.module}/viewer-request.js")
}

resource "aws_cloudfront_distribution" "site" {
  enabled             = true
  default_root_object = "index.html"
  is_ipv6_enabled     = true
  http_version        = "http2and3"
  price_class         = "PriceClass_100"

  origin {
    domain_name              = local.bucket_domain
    origin_access_control_id = module.static_origin.origin_access_control_id
    origin_id                = local.website_origin
  }

  default_cache_behavior {
    allowed_methods        = ["GET", "HEAD"]
    cached_methods         = ["GET", "HEAD"]
    cache_policy_id        = "4135ea2d-6df8-44a3-9df3-4b5a84be39ad"
    compress               = true
    target_origin_id       = local.website_origin
    viewer_protocol_policy = "redirect-to-https"

    function_association {
      event_type   = "viewer-request"
      function_arn = aws_cloudfront_function.index.arn
    }
  }

  restrictions {
    geo_restriction {
      restriction_type = "none"
    }
  }

  viewer_certificate {
    cloudfront_default_certificate = true
  }
}

resource "aws_s3_bucket_policy" "site" {
  bucket = module.static_origin.bucket_name
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Sid       = "AllowPersonalCloudFrontDistribution"
      Effect    = "Allow"
      Principal = { Service = "cloudfront.amazonaws.com" }
      Action    = "s3:GetObject"
      Resource  = "arn:aws:s3:::${module.static_origin.bucket_name}/*"
      Condition = {
        StringEquals = { "AWS:SourceArn" = aws_cloudfront_distribution.site.arn }
      }
    }]
  })
}
