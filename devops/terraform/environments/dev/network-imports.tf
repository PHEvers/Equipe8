import {
  to = aws_vpc.dev
  id = var.dev_network.ids.vpc
}

import {
  to = aws_subnet.api
  id = var.dev_network.ids.subnet
}

import {
  to = aws_internet_gateway.dev
  id = var.dev_network.ids.gateway
}

import {
  to = aws_route_table.api
  id = var.dev_network.ids.route_table
}

import {
  to = aws_route_table_association.api
  id = "${var.dev_network.ids.subnet}/${var.dev_network.ids.route_table}"
}

import {
  to = aws_security_group.api
  id = var.dev_network.ids.security_group
}

import {
  to = aws_instance.api
  id = var.dev_network.ids.instance
}
