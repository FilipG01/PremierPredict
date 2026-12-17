# Group the private subnets for RDS
resource "aws_db_subnet_group" "database" {
  name = "${var.project_name}-db-subnet-group"

  subnet_ids = [
    aws_subnet.private_a.id,
    aws_subnet.private_b.id
  ]

  tags = {
    Name = "${var.project_name}-db-subnet-group"
  }
}

# Create the PostgreSQL database instance
resource "aws_db_instance" "database" {
  identifier = "${var.project_name}-database"

  # Database engine configuration
  engine         = "postgres"
  engine_version = "17"
  instance_class = var.db_instance_class

  # Database storage configuration
  allocated_storage = var.db_storage_size
  storage_type      = "gp3"
  storage_encrypted = true

  # Database credentials
  db_name  = var.db_name
  username = var.db_username
  password = var.db_password
  port     = 5432

  # Network configuration
  db_subnet_group_name   = aws_db_subnet_group.database.name
  vpc_security_group_ids = [aws_security_group.database.id]
  publicly_accessible    = false

  # Availability and backup configuration
  multi_az                   = false
  backup_retention_period    = 1
  auto_minor_version_upgrade = true

  # Allow removal of the temporary project infrastructure
  deletion_protection = false
  skip_final_snapshot = true

  tags = {
    Name = "${var.project_name}-database"
  }
}