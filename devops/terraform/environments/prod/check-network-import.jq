# Recebe o plano JSON por stdin e a entrada privada por --slurpfile inputs.
{
    "aws_vpc.prod": $inputs[0].prod_network.ids.vpc,
    "aws_subnet.api": $inputs[0].prod_network.ids.subnet,
    "aws_internet_gateway.prod": $inputs[0].prod_network.ids.gateway,
    "aws_route_table.api": $inputs[0].prod_network.ids.route_table,
    "aws_route_table_association.api": ($inputs[0].prod_network.ids.subnet + "/" + $inputs[0].prod_network.ids.route_table),
    "aws_security_group.api": $inputs[0].prod_network.ids.security_group,
    "aws_instance.api": $inputs[0].prod_network.ids.instance,
    "aws_cloudfront_vpc_origin.api": $inputs[0].prod_edge.vpc_origin_id
  } as $expected
| [.resource_changes[]? | select(.mode == "managed")] as $managed
| ($managed | map(select(.change.importing != null))) as $imports
| (.errored != true)
  and (.complete != false)
  and (((.resource_drift // []) | length) == 0)
  and (((.deferred_changes // []) | length) == 0)
  and (((.action_invocations // []) | length) == 0)
  and all($managed[]; .change.actions == ["no-op"] and .previous_address == null)
  and (($imports | length) == ($expected | length))
  and (($imports | map({key: .address, value: .change.importing.id}) | from_entries) == $expected)
