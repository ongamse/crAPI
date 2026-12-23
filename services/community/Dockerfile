# Licensed under the Apache License, Version 2.0 (the “License”);
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#         http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an “AS IS” BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.


# GoLang Build
FROM golang:1.21-alpine AS builder
ENV GO111MODULE=on \
    CGO_ENABLED=0
WORKDIR /build
COPY ./go.mod .
COPY ./go.sum .
RUN go mod download
COPY ./main.go ./main.go
COPY ./api ./api
RUN go mod vendor
RUN ls -al
RUN go build -o main .
RUN go test -v ./...
WORKDIR /dist
RUN cp /build/main .

# Main Image
FROM alpine:3

# go
WORKDIR /app
RUN apk update && apk add --no-cache curl openssl
COPY --from=builder /dist/main /app/main
COPY certs /app/certs
# The TLS private key is not committed; generate a self-signed pair at build time unless one was supplied (see services/gencert.sh)
RUN [ -f /app/certs/server.key ] || openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 3650 \
    -keyout /app/certs/server.key -out /app/certs/server.crt -subj "/CN=community"
COPY health.sh /app/health.sh
RUN ls -al /app

ARG SERVER_PORT
EXPOSE ${SERVER_PORT}
# Expose profiling port
EXPOSE 6060
CMD /app/main
