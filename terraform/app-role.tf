resource "vault_policy" "postgres_policy" {
  name = "postgres-app-policy"

  policy = <<EOT
# Lees credentials voor PostgreSQL
path "database/creds/postgres-role" {
  capabilities = ["read"]
}

# Lees credential informatie
path "database/config/postgres-connection" {
  capabilities = ["read"]
}
EOT
}

resource "vault_auth_backend" "approle" {
  type = "approle"
  path = "approle"
}

resource "vault_approle_auth_backend_role" "postgres_app" {
  backend   = vault_auth_backend.approle.path
  role_name = "postgres-app"

  token_policies = [vault_policy.postgres_policy.name]
  token_ttl      = 1800
  token_max_ttl  = 7200

  bind_secret_id = true
}