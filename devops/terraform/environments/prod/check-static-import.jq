# Recebe o plano JSON por stdin e a entrada privada por --slurpfile inputs.
($inputs[0].prod_static_origin) as $origin
| {
    "module.static_origin.aws_s3_bucket.this": $origin.bucket_name,
    "module.static_origin.aws_s3_bucket_public_access_block.this": $origin.bucket_name,
    "module.static_origin.aws_s3_bucket_ownership_controls.this": $origin.bucket_name,
    "module.static_origin.aws_cloudfront_origin_access_control.this": $origin.oac_id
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
