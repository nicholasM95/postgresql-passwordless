output "vault_approle_role_id" {
  value       = vault_approle_auth_backend_role.postgres_app.role_id
  description = "AppRole Role ID voor authenticatie"
}

output "vault_approle_secret_id" {
  value       = vault_approle_auth_backend_role_secret_id.postgres_app_secret.secret_id
  description = "AppRole Secret ID voor authenticatie"
  sensitive   = true
}