output "aws_account_id" {
  value = var.aws_account_id
}

output "site_bucket" {
  value = module.static_origin.bucket_name
}

output "site_url" {
  value = "https://${aws_cloudfront_distribution.site.domain_name}"
}

output "distribution_id" {
  value = aws_cloudfront_distribution.site.id
}
