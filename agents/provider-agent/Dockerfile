
FROM golang:1.23-alpine AS build

WORKDIR /src
RUN apk add --no-cache ca-certificates git

COPY go.mod ./
RUN go mod download

COPY cmd ./cmd
COPY internal ./internal

RUN CGO_ENABLED=0 GOOS=linux GOARCH=$(go env GOARCH) \
    go build -trimpath -ldflags="-s -w" \
    -o /out/provider-agent ./cmd/provider-agent

FROM alpine:3.21

RUN apk add --no-cache ca-certificates \
    && addgroup -S dgcm \
    && adduser -S -G dgcm -h /var/lib/dgcm dgcm \
    && mkdir -p /var/lib/dgcm/workloads /var/lib/dgcm/checkpoints \
    && chown -R dgcm:dgcm /var/lib/dgcm

COPY --from=build /out/provider-agent /usr/local/bin/provider-agent

ENV DGCM_WORKLOAD_ROOT=/var/lib/dgcm/workloads \
    DGCM_CHECKPOINT_ROOT=/var/lib/dgcm/checkpoints \
    DGCM_METRICS_ADDRESS=0.0.0.0:9090 \
    DGCM_REQUIRE_TLS=true

USER dgcm:dgcm
EXPOSE 9090

ENTRYPOINT ["/usr/local/bin/provider-agent"]
