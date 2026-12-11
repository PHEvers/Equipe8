# Ultimo lote de Producao. O grupo gerenciado do CloudFront e apenas referenciado.
import {
  to = aws_vpc.prod
  id = var.prod_network.ids.vpc
}

import {
  to = aws_subnet.api
  id = var.prod_network.ids.subnet
}

import {
  to = aws_internet_gateway.prod
  id = var.prod_network.ids.gateway
}

import {
  to = aws_route_table.api
  id = var.prod_network.ids.route_table
}

import {
  to = aws_route_table_association.api
  id = "${var.prod_network.ids.subnet}/${var.prod_network.ids.route_table}"
}

import {
  to = aws_security_group.api
  id = var.prod_network.ids.security_group
}

import {
  to = aws_instance.api
  id = var.prod_network.ids.instance
}

import {
  to = aws_cloudfront_vpc_origin.api
  id = var.prod_edge.vpc_origin_id
}
