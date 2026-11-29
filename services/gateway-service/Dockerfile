FROM golang:1.21-bookworm AS builder
WORKDIR /app

COPY go.* ./
RUN go mod download

COPY . ./

# Build the binary.
RUN go build -v -o server

FROM debian:bookworm-slim
SHELL ["/bin/bash", "-c"]
WORKDIR /app

RUN set -x && apt-get update && DEBIAN_FRONTEND=noninteractive apt-get install -y \
    ca-certificates openssl && \
    rm -rf /var/lib/apt/lists/*

# Copy the binary to the production image from the builder stage.
COPY --from=builder /app/server /app/server
# No TLS key material is baked into the image. entrypoint.sh uses TLS_CERTIFICATE /
# TLS_KEY when mounted, otherwise generates an ephemeral self-signed pair at start-up.
COPY entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

EXPOSE 443

CMD ["/app/entrypoint.sh"]

