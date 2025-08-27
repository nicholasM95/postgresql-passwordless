variable "vault_token" {
  description = "Vault root token"
  type        = string
  sensitive   = true
  default     = "myroot"
}

variable "vault_address" {
  description = "Vault address"
  type        = string
  default     = "http://127.0.0.1:8200"
}

variable "postgres_host" {
  description = "PostgreSQL host"
  type        = string
  default     = "postgres"
}

variable "postgres_port" {
  description = "PostgreSQL port"
  type        = string
  default     = "5432"
}

variable "postgres_database" {
  description = "PostgreSQL database name"
  type        = string
  default     = "my_app_db"
}

variable "postgres_admin_username" {
  description = "PostgreSQL admin username"
  type        = string
  default     = "vault"
}

variable "postgres_admin_password" {
  description = "PostgreSQL admin password"
  type        = string
  sensitive   = true
  default     = "vaultpassword"
}