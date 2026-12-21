#!/bin/bash

set -e

dnf update -y

dnf install -y java-21-amazon-corretto-headless nginx

# Ensure AWS CLI is available
if ! command -v aws >/dev/null 2>&1; then
    dnf install -y awscli-2
fi

# Create a dedicated application user
if ! id premierpredict >/dev/null 2>&1; then
    useradd --system --no-create-home --shell /sbin/nologin premierpredict
fi

# Create application directories
mkdir -p /opt/premierpredict/backend
mkdir -p /opt/premierpredict/frontend
mkdir -p /etc/premierpredict

# Configure directory ownership and permissions
chown -R premierpredict:premierpredict /opt/premierpredict/backend
chmod 755 /opt/premierpredict
chmod 755 /opt/premierpredict/frontend
chmod 700 /etc/premierpredict

# Install Spring Boot systemd service
cat > /etc/systemd/system/premierpredict.service <<'EOF'
${service_config}
EOF

# Install Nginx configuration
cat > /etc/nginx/nginx.conf <<'EOF'
${nginx_config}
EOF

# Create temporary frontend landing page
cat > /opt/premierpredict/frontend/index.html <<'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>PremierPredict</title>
</head>
<body>
    <h1>PremierPredict</h1>
    <p>Application infrastructure successfully provisioned.</p>
    <p>Awaiting automated application deployment.</p>
</body>
</html>
EOF

# Reload systemd configuration
systemctl daemon-reload

# Enable backend service for future startup
systemctl enable premierpredict

# Validate and start Nginx
nginx -t
systemctl enable nginx
systemctl restart nginx

# Enable AWS Systems Manager Agent
systemctl enable amazon-ssm-agent
systemctl start amazon-ssm-agent