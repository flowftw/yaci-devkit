#!/bin/sh
set -eu

CLUSTER_NAME="${CLUSTER_NAME:-yaci-operator}"
K3S_IMAGE="${K3S_IMAGE:-rancher/k3s:v1.32.2-k3s1}"
KUBECONFIG="${KUBECONFIG:-/kubeconfig/config}"
READY_FILE=/kubeconfig/ready

mkdir -p "$(dirname "$KUBECONFIG")"
rm -f "$READY_FILE"

cleanup() {
  status=$?
  trap - EXIT INT TERM
  k3d cluster delete "$CLUSTER_NAME" >/dev/null 2>&1 || true
  rm -f "$READY_FILE" "$KUBECONFIG"
  exit "$status"
}
trap cleanup EXIT
trap 'exit 143' TERM
trap 'exit 130' INT

if ! k3d cluster list "$CLUSTER_NAME" --no-headers 2>/dev/null | grep -q "$CLUSTER_NAME"; then
  k3d cluster create "$CLUSTER_NAME" \
    --servers 1 \
    --agents 0 \
    --image "$K3S_IMAGE" \
    --wait \
    --timeout 5m \
    --k3s-arg "--tls-san=host.docker.internal@server:0" \
    --kubeconfig-update-default=false \
    --kubeconfig-switch-context=false
else
  k3d cluster start "$CLUSTER_NAME" >/dev/null 2>&1 || true
fi

k3d kubeconfig merge "$CLUSTER_NAME" \
  --output "$KUBECONFIG" \
  --overwrite \
  --kubeconfig-switch-context=false

sed -i -E 's#(server: https://)[^/:]+(:[0-9]+)#\1host.docker.internal\2#g' "$KUBECONFIG"
chmod 0644 "$KUBECONFIG"

attempt=0
until kubectl get --raw=/readyz >/dev/null 2>&1; do
  attempt=$((attempt + 1))
  if [ "$attempt" -ge 60 ]; then
    echo "Kubernetes API did not become ready" >&2
    exit 1
  fi
  sleep 2
done

touch "$READY_FILE"
while true; do
  sleep 1
done
