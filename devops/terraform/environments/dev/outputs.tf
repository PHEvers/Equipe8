output "site_bucket_name" {
  description = "Bucket de origem do frontend."
  value       = module.static_origin.bucket_name
}

output "origin_access_control_id" {
  description = "OAC cadastrado para a origem estática."
  value       = module.static_origin.origin_access_control_id
}
