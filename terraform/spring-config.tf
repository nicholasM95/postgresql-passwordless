resource "local_file" "config" {
  content = templatefile("../src/main/resources/application.template", {
    role_id   = vault_approle_auth_backend_role.postgres_app.role_id
    secret_id = vault_approle_auth_backend_role_secret_id.postgres_app_secret.secret_id
  })
  filename = "../src/main/resources/application.properties"
}
