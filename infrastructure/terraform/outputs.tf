output "vpc_id" {
  description = "PremierPredict VPC ID"
  value       = aws_vpc.main.id
}

output "public_subnet_id" {
  description = "Application server subnet ID"
  value       = aws_subnet.public.id
}

output "private_subnet_ids" {
  description = "Private database subnet IDs"
  value = [
    aws_subnet.private_a.id,
    aws_subnet.private_b.id
  ]
}

output "application_security_group_id" {
  description = "Application server security group ID"
  value       = aws_security_group.application.id
}

output "database_security_group_id" {
  description = "Database security group ID"
  value       = aws_security_group.database.id
}

output "application_instance_id" {
  description = "EC2 application server instance ID"
  value       = aws_instance.application.id
}

output "application_public_ip" {
  description = "Public IP address of the application server"
  value       = aws_instance.application.public_ip
}

output "application_url" {
  description = "Initial public application URL"
  value       = "http://${aws_instance.application.public_ip}"
}

output "ssh_command" {
  description = "Command for connecting to the application server"
  value       = "ssh -i ~/.ssh/premierpredict ec2-user@${aws_instance.application.public_ip}"
}

output "database_instance_id" {
  description = "RDS database instance identifier"
  value       = aws_db_instance.database.id
}

output "database_host" {
  description = "PostgreSQL database hostname"
  value       = aws_db_instance.database.address
}

output "database_port" {
  description = "PostgreSQL database port"
  value       = aws_db_instance.database.port
}

output "database_name" {
  description = "PostgreSQL database name"
  value       = aws_db_instance.database.db_name
}

output "database_jdbc_url" {
  description = "JDBC connection URL for Spring Boot"
  value       = "jdbc:postgresql://${aws_db_instance.database.address}:${aws_db_instance.database.port}/${aws_db_instance.database.db_name}"
}

output "deployment_bucket_name" {
  description = "S3 bucket used to store deployment artifacts"
  value = aws_s3_bucket.deployment.id
}

output "database_username" {
  description = "PostgreSQL database username"
  value = aws_db_instance.database.username
}