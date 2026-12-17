# Security group for the EC2 application server
resource "aws_security_group" "application" {
  name        = "${var.project_name}-application-sg"
  description = "Controls access to the application server"
  vpc_id      = aws_vpc.main.id

  tags = {
    Name = "${var.project_name}-application-sg"
  }
}

# Allow public HTTP traffic
resource "aws_vpc_security_group_ingress_rule" "http" {
  security_group_id = aws_security_group.application.id
  description       = "Allow public HTTP traffic"

  cidr_ipv4   = "0.0.0.0/0"
  from_port   = 80
  to_port     = 80
  ip_protocol = "tcp"
}

# Allow public HTTPS traffic
resource "aws_vpc_security_group_ingress_rule" "https" {
  security_group_id = aws_security_group.application.id
  description       = "Allow public HTTPS traffic"

  cidr_ipv4   = "0.0.0.0/0"
  from_port   = 443
  to_port     = 443
  ip_protocol = "tcp"
}

# Restrict SSH access
resource "aws_vpc_security_group_ingress_rule" "ssh" {
  security_group_id = aws_security_group.application.id
  description       = "Allow administrator SSH access"

  cidr_ipv4   = var.admin_ip
  from_port   = 22
  to_port     = 22
  ip_protocol = "tcp"
}

# Allow outbound application traffic
resource "aws_vpc_security_group_egress_rule" "application_outbound" {
  security_group_id = aws_security_group.application.id

  cidr_ipv4   = "0.0.0.0/0"
  ip_protocol = "-1"
}

# Security group for the PostgreSQL database
resource "aws_security_group" "database" {
  name        = "${var.project_name}-database-sg"
  description = "Restricts database access to the application server"
  vpc_id      = aws_vpc.main.id

  tags = {
    Name = "${var.project_name}-database-sg"
  }
}

# Only allow PostgreSQL connections from the application security group
resource "aws_vpc_security_group_ingress_rule" "postgresql" {
  security_group_id = aws_security_group.database.id
  description       = "Allow PostgreSQL access from application server"

  referenced_security_group_id = aws_security_group.application.id

  from_port   = 5432
  to_port     = 5432
  ip_protocol = "tcp"
}