#!/bin/sh
set -eu

SCRIPT_DIR=$(CDPATH= cd "$(dirname "$0")" && pwd)
OPERATOR_DIR=$(CDPATH= cd "$SCRIPT_DIR/.." && pwd)
COMPOSE_FILE="$OPERATOR_DIR/docker-compose.yml"
API_HOST="${K3D_API_HOST:-127.0.0.1}"
OUTPUT_DIR="."
OUTPUT="$OUTPUT_DIR/config"

docker compose -f "$COMPOSE_FILE" cp cluster:/kubeconfig/config "$OUTPUT"
sed "s/host\\.docker\\.internal/$API_HOST/g" "$OUTPUT" > "$OUTPUT.host"
mv "$OUTPUT.host" "$OUTPUT"
chmod 600 "$OUTPUT"

printf '%s\n' \
  "Kubeconfig written to $OUTPUT" \
  "" \
  "Use it with:" \
  "  export KUBECONFIG=$OUTPUT" \
  "  kubectl get nodes" \
  "" \
  "Or for one command:" \
  "  KUBECONFIG=$OUTPUT kubectl get pods -A" \
  "" \
  "Remove $OUTPUT_DIR when finished."
