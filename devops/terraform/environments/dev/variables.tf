variable "aws_region" {
  description = "Região dos recursos regionais do Radar."
  type        = string
  default     = "us-east-1"
}

variable "aws_account_id" {
  description = "Conta AWS autorizada para operações deste ambiente."
  type        = string

  validation {
    condition     = can(regex("^[0-9]{12}$", var.aws_account_id))
    error_message = "Informe o ID de 12 dígitos da conta autorizada."
  }
}
