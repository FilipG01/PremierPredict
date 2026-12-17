variable "aws_region" {
  description = "AWS region used for deployment"
  type        = string
  default     = "us-east-1"
}

variable "project_name" {
  description = "Name of the application"
  type        = string
  default     = "premierpredict"
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "production"
}

variable "admin_ip" {
  description = "Administrator IP address in CIDR notation"
  type        = string

  validation {
    condition = (
      can(cidrnetmask(var.admin_ip)) &&
      endswith(var.admin_ip, "/32")
    )
    error_message = "Provide a single IPv4 address using /32 notation."
  }
}

variable "instance_type" {
  description = "EC2 instance type for the application server"
  type        = string
  default     = "t3.small"
}

variable "root_volume_size" {
  description = "Application server storage size in GiB"
  type        = number
  default     = 20
}

variable "ssh_public_key_path" {
  description = "Path to the administrator SSH public key"
  type        = string
  default     = "~/.ssh/premierpredict.pub"
}

variable "db_instance_class" {
  description = "RDS database instance class"
  type        = string
  default     = "db.t3.micro"
}

variable "db_storage_size" {
  description = "Database storage size in GiB"
  type        = number
  default     = 20
}

variable "db_name" {
  description = "Name of the PostgreSQL database"
  type        = string
  default     = "premierpredict"
}

variable "db_username" {
  description = "Database administrator username"
  type        = string
  default     = "premierpredict_admin"
}

variable "db_password" {
  description = "Database administrator password"
  type        = string
  sensitive   = true

  validation {
    condition     = length(var.db_password) >= 16
    error_message = "Database password must contain at least 16 characters."
  }
}

variable "ssh_public_key" {
  description = "SSH public key supplied by the deployment pipeline"
  type = string
  default = null
}