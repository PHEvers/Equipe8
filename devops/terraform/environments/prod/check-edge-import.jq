# Recebe o plano JSON por stdin e a entrada privada por --slurpfile inputs.
{
    "aws_cloudfront_distribution.site": $inputs[0].prod_edge.distribution_id,
    "aws_s3_bucket_policy.site": $inputs[0].prod_static_origin.bucket_name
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
