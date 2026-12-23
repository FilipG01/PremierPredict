#!/bin/bash

set -euo pipefail

# Deployment arguments supplied by GitHub Actions
DEPLOYMENT_BUCKET="$1"
RELEASE_ID="$2"
DB_HOST="$3"
DB_PORT="$4"
DB_NAME="$5"
DB_USERNAME="$6"
AWS_REGION="$7"
ADMIN_EMAIL="$8"

# Application directories
APP_DIR="/opt/premierpredict"
CONFIG_DIR="/etc/premierpredict"
TEMP_DIR=$(mktemp -d)

# Remove temporary deployment files when the script finishes
trap 'rm -rf "$TEMP_DIR"' EXIT

echo "Starting PremierPredict deployment"

# Wait for initial EC2 provisioning to finish
cloud-init status --wait

# Download compiled application files from S3
echo "Downloading application artifacts"

aws s3 cp \
    "s3://$DEPLOYMENT_BUCKET/releases/$RELEASE_ID/backend.jar" \
    "$TEMP_DIR/backend.jar" \
    --region "$AWS_REGION"

aws s3 cp \
    "s3://$DEPLOYMENT_BUCKET/releases/$RELEASE_ID/frontend.tar.gz" \
    "$TEMP_DIR/frontend.tar.gz" \
    --region "$AWS_REGION"

# Extract frontend files
mkdir -p "$TEMP_DIR/frontend"

tar -xzf "$TEMP_DIR/frontend.tar.gz" \
    -C "$TEMP_DIR/frontend"

# Verify that the required application files exist
test -s "$TEMP_DIR/backend.jar"
test -f "$TEMP_DIR/frontend/index.html"

# Retrieve encrypted application secrets
echo "Retrieving application configuration"

get_secret() {
    aws ssm get-parameter \
        --name "/premierpredict/production/$1" \
        --with-decryption \
        --query "Parameter.Value" \
        --output text \
        --region "$AWS_REGION"
}

DB_PASSWORD=$(get_secret db-password)
FOOTBALL_API_KEY=$(get_secret football-api-key)
ADMIN_PASSWORD=$(get_secret admin-password)

# Validate configuration
for name in DB_PASSWORD FOOTBALL_API_KEY ADMIN_PASSWORD ADMIN_EMAIL; do
    if [[ -z "${!name}" || "${!name}" == *$'\n'* || "${!name}" == *$'\r'* ]]; then
        echo "Missing or invalid configuration: $name"
        exit 1
    fi
done

# Create the protected backend environment file
mkdir -p "$CONFIG_DIR"
chmod 700 "$CONFIG_DIR"

umask 077

# Escape characters with special meaning in systemd environment files
escape_env() {
    printf '%s' "$1" | sed 's/[\\"$`]/\\&/g'
}

cat > "$TEMP_DIR/backend.env" <<EOF
DB_HOST=$DB_HOST
DB_PORT=$DB_PORT
DB_NAME=$DB_NAME
DB_USERNAME=$DB_USERNAME
DB_PASSWORD="$(escape_env "$DB_PASSWORD")"
FOOTBALL_API_KEY="$(escape_env "$FOOTBALL_API_KEY")"
FOOTBALL_SYNC_ENABLED=true
FOOTBALL_SYNC_ON_STARTUP=true
ADMIN_EMAIL="$(escape_env "$ADMIN_EMAIL")"
ADMIN_PASSWORD="$(escape_env "$ADMIN_PASSWORD")"
SERVER_ADDRESS=127.0.0.1
SERVER_PORT=8080
EOF

install -o root -g root -m 600 \
    "$TEMP_DIR/backend.env" "$CONFIG_DIR/backend.env"

rm -f "$TEMP_DIR/backend.env"

unset DB_PASSWORD FOOTBALL_API_KEY ADMIN_PASSWORD

# Restore normal permissions for application files
umask 022

# Stop the existing backend
echo "Installing backend application"

systemctl stop premierpredict

install -o root -g premierpredict -m 640 \
    "$TEMP_DIR/backend.jar" \
    "$APP_DIR/backend/backend.jar"

# Install the frontend application
echo "Installing frontend application"

find "$APP_DIR/frontend" -mindepth 1 -delete

cp -r "$TEMP_DIR/frontend/." "$APP_DIR/frontend/"

chown -R root:root "$APP_DIR/frontend"

find "$APP_DIR/frontend" -type d -exec chmod 755 {} \;
find "$APP_DIR/frontend" -type f -exec chmod 644 {} \;

# Start the backend and reload Nginx
echo "Starting application services"

systemctl daemon-reload
systemctl start premierpredict

nginx -t
systemctl reload nginx

# Verify backend health
echo "Checking backend health"

for attempt in $(seq 1 30); do
    if curl --fail --silent --max-time 5 \
        http://127.0.0.1:8080/actuator/health \
        > /dev/null; then

        echo "Backend health check successful"

        # Verify frontend availability
        curl --fail --silent --max-time 5 \
            http://127.0.0.1/ > /dev/null

        echo "Frontend health check successful"
        echo "PremierPredict deployment completed successfully"

        exit 0
    fi

    sleep 5
done

echo "Deployment failed: backend health check unsuccessful"

exit 1