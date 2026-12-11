variable "dev_network" {
  description = "Inventario revisado da VPC e da EC2 de Dev, fornecido fora do Git."
  type = object({
    ids = object({
      instance       = string
      vpc            = string
      subnet         = string
      gateway        = string
      route_table    = string
      security_group = string
    })
    vpc_cidr               = string
    subnet_cidr            = string
    availability_zone      = string
    default_route_cidr     = string
    cloudfront_prefix_list = string
    api_egress_cidr        = string
    ami                    = string
    key_name               = string
    private_ip             = string
    tags = object({
      instance       = map(string)
      vpc            = map(string)
      subnet         = map(string)
      gateway        = map(string)
      route_table    = map(string)
      security_group = map(string)
    })
  })
}

resource "aws_vpc" "dev" {
  cidr_block           = var.dev_network.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true
  tags                 = var.dev_network.tags.vpc

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_subnet" "api" {
  vpc_id                              = aws_vpc.dev.id
  cidr_block                          = var.dev_network.subnet_cidr
  availability_zone                   = var.dev_network.availability_zone
  map_public_ip_on_launch             = false
  private_dns_hostname_type_on_launch = "ip-name"
  tags                                = var.dev_network.tags.subnet

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_internet_gateway" "dev" {
  vpc_id = aws_vpc.dev.id
  tags   = var.dev_network.tags.gateway

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_route_table" "api" {
  vpc_id = aws_vpc.dev.id
  tags   = var.dev_network.tags.route_table

  route {
    cidr_block = var.dev_network.default_route_cidr
    gateway_id = aws_internet_gateway.dev.id
  }

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_route_table_association" "api" {
  subnet_id      = aws_subnet.api.id
  route_table_id = aws_route_table.api.id

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_security_group" "api" {
  name        = "equipe8-radar-api-dev-sg"
  description = "Radar Dev API; no public SSH ingress"
  vpc_id      = aws_vpc.dev.id
  tags        = var.dev_network.tags.security_group

  ingress {
    description     = "CloudFront origin traffic for Radar Dev"
    protocol        = "tcp"
    from_port       = 8080
    to_port         = 8080
    prefix_list_ids = [var.dev_network.cloudfront_prefix_list]
  }

  egress {
    protocol    = "-1"
    from_port   = 0
    to_port     = 0
    cidr_blocks = [var.dev_network.api_egress_cidr]
  }

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_instance" "api" {
  ami                         = var.dev_network.ami
  instance_type               = "t3.micro"
  subnet_id                   = aws_subnet.api.id
  vpc_security_group_ids      = [aws_security_group.api.id]
  associate_public_ip_address = true
  private_ip                  = var.dev_network.private_ip
  key_name                    = var.dev_network.key_name
  ebs_optimized               = true
  tags                        = var.dev_network.tags.instance

  credit_specification {
    cpu_credits = "unlimited"
  }

  metadata_options {
    http_endpoint               = "enabled"
    http_put_response_hop_limit = 2
    http_tokens                 = "required"
    instance_metadata_tags      = "disabled"
  }

  private_dns_name_options {
    hostname_type = "ip-name"
  }

  root_block_device {
    delete_on_termination = true
    encrypted             = false
    iops                  = 3000
    throughput            = 125
    volume_size           = 8
    volume_type           = "gp3"
  }

  lifecycle {
    prevent_destroy = true
    ignore_changes  = [user_data, user_data_base64]
  }
}
