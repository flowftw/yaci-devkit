# Local operator e2e with Docker Compose

This first draft runs a single-node k3d cluster and the operator as separate containers in the same Compose project. The operator is **not** deployed inside Kubernetes. It connects to the k3d API using k3d's default admin kubeconfig.

The admin kubeconfig grants full cluster access and is only for local e2e testing. No in-cluster service account or RBAC is created by this setup.

## Prerequisites

- Docker 20.10.5+ with a recent Compose plugin
- Access to `/var/run/docker.sock`
- No host `kubectl`, `helm`, `kind`, or `k3d` installation is required

## Start

From `applications/operator`:

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f operator
```

The `cluster` service creates the k3d cluster, writes the kubeconfig to the Compose `kubeconfig` volume, and waits for the API to become ready. A one-shot `bootstrap` service installs the `CardanoNode` CRD. The `operator` service starts after both checks and uses `/kubeconfig/config` through its `KUBECONFIG` environment variable.

The operator's Spring Boot endpoints are published on `http://localhost:18080` by default. Set `OPERATOR_PORT` to use a different host port.

## Install a test resource

The CRD is installed automatically during startup. Apply the devnet example:

```bash
docker compose run --rm kubectl apply -f /workspace/operator/k8s/examples/cardanonode-devnet.yaml
```

Inspect the resources reconciled by the external operator:

```bash
docker compose run --rm kubectl get cardanonodes -A
docker compose run --rm kubectl get pods,statefulsets,deployments -A
docker compose run --rm kubectl get cardanonode cardano-node-devnet -o yaml
```

The devnet example also enables Yaci Store and the Store UI, so those images must be pullable by the k3d node. To test only a Cardano node, use `k8s/examples/cardanonode.yaml` instead.

## Stop

```bash
docker compose down
```

Stopping the `cluster` service deletes its k3d cluster and removes the generated kubeconfig and ready marker. The named volume remains until `docker compose down -v` is run.

To copy the kubeconfig to the host for an installed `kubectl`, run this while the stack is up:

```bash
docker compose cp cluster:/kubeconfig/config "${TMPDIR:-/tmp}/yaci-operator-kubeconfig"
KUBECONFIG="${TMPDIR:-/tmp}/yaci-operator-kubeconfig" kubectl get nodes
```
