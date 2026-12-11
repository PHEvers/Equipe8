variable "aws_account_id" {
  description = "Conta pessoal autorizada a hospedar o ambiente."
  type        = string

  validation {
    condition     = can(regex("^[0-9]{12}$", var.aws_account_id)) && var.aws_account_id != "794196173640"
    error_message = "Use um ID de conta AWS pessoal de 12 dígitos, diferente da conta do SENAC."
  }
}
