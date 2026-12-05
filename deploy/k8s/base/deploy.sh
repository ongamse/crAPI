#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional custom JWKS key: place it in ../keys/jwks.json (not committed). Without it the
# identity service generates an ephemeral signing key.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n secret generic jwt-key-secret --from-file=../keys
else
  kubectl create -n secret generic jwt-key-secret
fi
kubectl apply -n crapi -f ./rbac

# Credentials are generated at deploy time and kept only in the cluster. An existing
# secret is reused so passwords already initialised in the DB volumes keep working.
if ! kubectl -n crapi get secret crapi-secrets >/dev/null 2>&1; then
  kubectl -n crapi create secret generic crapi-secrets \
    --from-literal=DB_PASSWORD="${DB_PASSWORD:-$(openssl rand -hex 16)}" \
    --from-literal=MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:-$(openssl rand -hex 16)}" \
    --from-literal=SECRET_KEY="${SECRET_KEY:-$(openssl rand -hex 32)}" \
    --from-literal=API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:-$(openssl rand -hex 16)}"
fi
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
