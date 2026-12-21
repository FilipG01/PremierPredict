# Retrieve the latest Amazon Linux 2023 image
data "aws_ami" "amazon_linux" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-2023.*-kernel-*-x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }

  filter {
    name   = "state"
    values = ["available"]
  }
}

# Register the administrator's public SSH key
resource "aws_key_pair" "administrator" {
  key_name   = "${var.project_name}-key"
  public_key = var.ssh_public_key != null ? var.ssh_public_key : file(pathexpand(var.ssh_public_key_path))
}

# Create the application server
resource "aws_instance" "application" {
  ami           = data.aws_ami.amazon_linux.id
  instance_type = var.instance_type

  subnet_id              = aws_subnet.public.id
  vpc_security_group_ids = [aws_security_group.application.id]

  associate_public_ip_address = true
  key_name                    = aws_key_pair.administrator.key_name
  iam_instance_profile = "LabInstanceProfile"

  # Configure the server during its first startup
  user_data = templatefile("${path.module}/user-data.sh", {
    service_config = file("${path.module}/premierpredict.service")
    nginx_config = file("${path.module}/nginx.conf")
  })
  user_data_replace_on_change = true

  # Require secure instance metadata access
  metadata_options {
    http_endpoint = "enabled"
    http_tokens   = "required"
  }

  # Configure encrypted instance storage
  root_block_device {
    volume_type           = "gp3"
    volume_size           = var.root_volume_size
    encrypted             = true
    delete_on_termination = true
  }

  depends_on = [
    aws_route_table_association.public
  ]

  tags = {
    Name = "${var.project_name}-application-server"
  }
}