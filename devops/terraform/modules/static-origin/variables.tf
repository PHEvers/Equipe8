variable "bucket_name" {
  description = "Nome do bucket existente que serve o frontend."
  type        = string
}

variable "oac_name" {
  description = "Nome do Origin Access Control existente."
  type        = string
}

variable "oac_description" {
  description = "Descrição do OAC existente."
  type        = string
}
