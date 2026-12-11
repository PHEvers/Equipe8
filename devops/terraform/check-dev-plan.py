"""Check a Terraform plan read from stdin without printing its contents."""

import argparse
import json
import sys

EXPECTED_IMPORTS = {
    "module.static_origin.aws_s3_bucket.this": "equipe8-radar-dev-phevers-2026",
    "module.static_origin.aws_s3_bucket_public_access_block.this": "equipe8-radar-dev-phevers-2026",
    "module.static_origin.aws_s3_bucket_ownership_controls.this": "equipe8-radar-dev-phevers-2026",
    "module.static_origin.aws_cloudfront_origin_access_control.this": "E1A48WR1XI8MSG",
}


EXPECTED_EDGE_IMPORTS = {
    "aws_cloudfront_distribution.site": "E2CY6G066HVH33",
    "aws_s3_bucket_policy.site": "equipe8-radar-dev-phevers-2026",
}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=("import", "import-edge", "drift"))
    args = parser.parse_args()
    plan = json.load(sys.stdin)

    imports = {}
    for resource in plan.get("resource_changes", []):
        if resource["mode"] != "managed":
            continue
        change = resource["change"]
        if change["actions"] != ["no-op"] or resource.get("previous_address"):
            sys.exit("Plano rejeitado: há ação ou movimentação em recurso gerenciado.")
        if change.get("importing"):
            imports[resource["address"]] = change["importing"].get("id")

    if plan.get("errored") or plan.get("complete") is False or plan.get("deferred_changes"):
        sys.exit("Plano rejeitado: execução incompleta.")
    if plan.get("resource_drift"):
        sys.exit("Plano rejeitado: há divergência detectada no refresh.")

    expected_by_mode = {
        "import": EXPECTED_IMPORTS,
        "import-edge": EXPECTED_EDGE_IMPORTS,
    }
    if args.mode in expected_by_mode:
        if imports != expected_by_mode[args.mode]:
            sys.exit("Plano rejeitado: as importações diferem do lote Dev aprovado para revisão.")
        print(f"Plano de Dev: {len(imports)} importações esperadas e zero mutações de recursos.")
    elif imports or any(
        change["actions"] != ["no-op"]
        for change in plan.get("output_changes", {}).values()
    ):
        sys.exit("Drift: há importações pendentes ou alterações nas saídas do state.")
    else:
        print("Plano de Dev: sem alterações.")


if __name__ == "__main__":
    main()
