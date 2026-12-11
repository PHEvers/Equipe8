variable "prod_network" {
  description = "Inventario revisado da VPC e da EC2 de Producao, fornecido fora do Git."
  type = object({
    ids = object({
      instance       = string
      vpc            = string
      subnet         = string
      gateway        = string
      route_table    = string
      security_group = string
    })
    vpc_cidr                          = string
    subnet_cidr                       = string
    availability_zone                 = string
    cloudfront_service_security_group = string
    api_egress_cidr                   = string
    ami                               = string
    key_name                          = string
    private_ip                        = string
    kms_key_arn                       = string
    vpc_origin_name                   = string
    tags = object({
      instance       = map(string)
      vpc            = map(string)
      subnet         = map(string)
      gateway        = map(string)
      route_table    = map(string)
      security_group = map(string)
      vpc_origin     = map(string)
    })
  })
}

resource "aws_vpc" "prod" {
  cidr_block           = var.prod_network.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true
  tags                 = var.prod_network.tags.vpc

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_subnet" "api" {
  vpc_id                              = aws_vpc.prod.id
  cidr_block                          = var.prod_network.subnet_cidr
  availability_zone                   = var.prod_network.availability_zone
  map_public_ip_on_launch             = false
  private_dns_hostname_type_on_launch = "ip-name"
  tags                                = var.prod_network.tags.subnet

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_internet_gateway" "prod" {
  vpc_id = aws_vpc.prod.id
  tags   = var.prod_network.tags.gateway

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_route_table" "api" {
  vpc_id = aws_vpc.prod.id
  tags   = var.prod_network.tags.route_table

  route = []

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
  name        = "equipe8-radar-api-prod-sg"
  description = "Radar production API - CloudFront VPC origin"
  vpc_id      = aws_vpc.prod.id
  tags        = var.prod_network.tags.security_group

  ingress {
    protocol        = "tcp"
    from_port       = 8080
    to_port         = 8080
    security_groups = [var.prod_network.cloudfront_service_security_group]
  }

  egress {
    protocol    = "-1"
    from_port   = 0
    to_port     = 0
    cidr_blocks = [var.prod_network.api_egress_cidr]
  }

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_instance" "api" {
  ami                         = var.prod_network.ami
  instance_type               = "t3.micro"
  subnet_id                   = aws_subnet.api.id
  vpc_security_group_ids      = [aws_security_group.api.id]
  associate_public_ip_address = false
  private_ip                  = var.prod_network.private_ip
  key_name                    = var.prod_network.key_name
  ebs_optimized               = false
  tags                        = var.prod_network.tags.instance

  credit_specification {
    cpu_credits = "standard"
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
    encrypted             = true
    kms_key_id            = var.prod_network.kms_key_arn
    iops                  = 3000
    throughput            = 125
    volume_size           = 12
    volume_type           = "gp3"
  }

  lifecycle {
    prevent_destroy = true
    ignore_changes  = [user_data, user_data_base64]
  }
}

resource "aws_cloudfront_vpc_origin" "api" {
  tags = var.prod_network.tags.vpc_origin

  vpc_origin_endpoint_config {
    arn                    = aws_instance.api.arn
    name                   = var.prod_network.vpc_origin_name
    http_port              = 8080
    https_port             = 443
    origin_protocol_policy = "http-only"

    origin_ssl_protocols {
      items    = ["TLSv1.2"]
      quantity = 1
    }
  }

  lifecycle {
    prevent_destroy = true
  }
}
