FROM amazon/aws-cli:2.42.7@sha256:ada60c30ec4b9883051944b5bdc75a4cf3f7efd848b5e106a70bb4bdef373aa0

ARG TARGETARCH
RUN case "${TARGETARCH}" in \
      arm64) plugin_arch="linux_arm64" ;; \
      amd64) plugin_arch="linux_64bit" ;; \
      *) echo "Unsupported architecture: ${TARGETARCH}" >&2; exit 1 ;; \
    esac \
    && curl "https://s3.amazonaws.com/session-manager-downloads/plugin/latest/${plugin_arch}/session-manager-plugin.rpm" -o "session-manager-plugin.rpm"
RUN yum install -y session-manager-plugin.rpm openssh-clients nc jq socat

COPY port-forward.sh .

EXPOSE 1111
HEALTHCHECK --interval=1s --start-period=30s CMD ["nc", "-z", "localhost", "1111"]
ENTRYPOINT ["./port-forward.sh"]
