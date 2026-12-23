FROM ghcr.io/k3d-io/k3d:5.9.0 AS k3d

FROM alpine/k8s:1.32.2

COPY --from=k3d /bin/k3d /usr/local/bin/k3d
COPY cluster-entrypoint.sh /usr/local/bin/cluster-entrypoint.sh
RUN chmod 0755 /usr/local/bin/cluster-entrypoint.sh

ENTRYPOINT ["/usr/local/bin/cluster-entrypoint.sh"]
