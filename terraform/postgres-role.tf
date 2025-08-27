resource "vault_mount" "database" {
  path = "database"
  type = "database"

  description = "PostgreSQL dynamic database credentials"
}

resource "vault_database_secret_backend_connection" "postgres" {
  backend       = vault_mount.database.path
  name          = "postgres-connection"
  allowed_roles = ["postgres-role"]

  postgresql {
    connection_url = "postgresql://{{username}}:{{password}}@${var.postgres_host}:${var.postgres_port}/${var.postgres_database}?sslmode=disable"
    username       = var.postgres_admin_username
    password       = var.postgres_admin_password
  }

  verify_connection = true
}

resource "vault_database_secret_backend_role" "postgres_role" {
  backend = vault_mount.database.path
  name    = "postgres-role"
  db_name = vault_database_secret_backend_connection.postgres.name

  #default_ttl = 1800
  #max_ttl     = 3600

  default_ttl = 10
  max_ttl     = 15

  creation_statements = [
    "CREATE ROLE \"{{name}}\" WITH LOGIN PASSWORD '{{password}}' VALID UNTIL '{{expiration}}';",
    "GRANT CONNECT ON DATABASE ${var.postgres_database} TO \"{{name}}\";",
    "GRANT USAGE ON SCHEMA public TO \"{{name}}\";",
    "GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO \"{{name}}\";",
    "GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO \"{{name}}\";",
    "GRANT ALL PRIVILEGES ON DATABASE ${var.postgres_database} TO \"{{name}}\";",
    "ALTER DATABASE ${var.postgres_database} OWNER TO \"{{name}}\";"
  ]

  revocation_statements = [
    "DROP ROLE IF EXISTS \"{{name}}\";"
  ]
}

resource "vault_approle_auth_backend_role_secret_id" "postgres_app_secret" {
  backend   = vault_auth_backend.approle.path
  role_name = vault_approle_auth_backend_role.postgres_app.role_name
}