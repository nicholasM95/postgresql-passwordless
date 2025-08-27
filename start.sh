#!/bin/bash
set -e

check_java_version() {
    echo "Checking Java version..."

    # Check if Java is installed
    if ! command -v java &> /dev/null; then
        echo "Error: Java is not installed or not in PATH"
        exit 1
    fi

    # Get Java version
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
    echo "Found Java version: $JAVA_VERSION"

    # Extract major version number
    if [[ $JAVA_VERSION =~ ^1\.([0-9]+) ]]; then
        # For versions like 1.8, 1.7 (old format)
        MAJOR_VERSION=${BASH_REMATCH[1]}
    elif [[ $JAVA_VERSION =~ ^([0-9]+) ]]; then
        # For versions like 11, 17, 21, 24 (new format)
        MAJOR_VERSION=${BASH_REMATCH[1]}
    else
        echo "Error: Could not parse Java version"
        exit 1
    fi

    echo "Java major version: $MAJOR_VERSION"

    # Check if version is 24 or higher
    if [ "$MAJOR_VERSION" -lt 24 ]; then
        echo "Error: Java version $MAJOR_VERSION is too old. Java 24 or higher is required."
        exit 1
    fi

    echo "✓ Java version check passed (version $MAJOR_VERSION >= 24)"
}

check_java_version

# stop and remove existing resources
echo start vault and postgres
docker-compose down -v --rmi all --remove-orphans
docker-compose up -d

# configure vault with terraform
echo configure vault with terraform
cd terraform
terraform init
terraform plan
terraform apply -auto-approve

rm -rf .terraform
rm -rf .terraform.lock.hcl
rm -rf terraform.tfstate
rm -rf terraform.tfstate.backup
cd ..

# start spring boot service
echo start spring boot
./mvnw spring-boot:run