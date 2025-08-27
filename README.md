# postgresql-passwordless

A **Spring Boot demo project** that shows how to use **PostgreSQL** without static passwords.  
Instead, credentials are dynamically managed by **HashiCorp Vault**, which automatically rotates and refreshes them for improved security. 🚀

---

## ✨ Features
- 🔐 **Passwordless database access** with PostgreSQL
- ⚙️ **Integration with Vault** to fetch dynamic credentials
- 🔄 Automatic **credential rotation and refresh**
- 🛡️ No more hard-coded secrets
- 🏗️ **Infrastructure with Terraform** to provision Vault + PostgreSQL
- 🐳 **Docker Compose setup** to run the stack locally
- 📜 **start.sh script** to bring everything up with a single command

---

## ⚡ Requirements
Before starting, make sure you have the following installed locally:

- [Docker & Docker Compose](https://docs.docker.com/compose/)
- [Java 24](https://adoptium.net/)
- [Terraform](https://developer.hashicorp.com/terraform)

---

## 📷 Demo
Start the demo!
```
./start.sh
```

Application logs:
![application_log](application_log.png)

PostgreSQL roles:
![pg_roles](pg_roles.png)

