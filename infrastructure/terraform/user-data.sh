#!/bin/bash

set -e

# Update installed packages
dnf update -y

# Install Java 21 and Nginx
dnf install -y java-21-amazon-corretto-headless nginx

# Create application directories
mkdir -p /opt/premierpredict/backend
mkdir -p /opt/premierpredict/frontend

# Create a temporary landing page
cat > /usr/share/nginx/html/index.html <<'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>PremierPredict</title>
</head>
<body>
    <h1>PremierPredict</h1>
    <p>Application infrastructure successfully provisioned.</p>
</body>
</html>
EOF

# Enable and start Nginx
systemctl enable nginx
systemctl start nginx