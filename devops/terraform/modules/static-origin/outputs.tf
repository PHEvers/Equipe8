output "bucket_name" {
  description = "Nome do bucket estático."
  value       = aws_s3_bucket.this.id
}

output "origin_access_control_id" {
  description = "Identificador do OAC."
  value       = aws_cloudfront_origin_access_control.this.id
}
