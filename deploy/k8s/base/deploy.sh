#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional: supply your own signing key (JWKS with private key) as ../keys/jwks.json.
# It is never committed; without it identity generates an ephemeral RSA key.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n secret generic jwt-key-secret --from-file=../keys
fi
# Generate random credentials unless a crapi-credentials secret already exists.
# They are never stored in git.
if ! kubectl get secret -n crapi crapi-credentials >/dev/null 2>&1; then
  DB_PASSWORD="${DB_PASSWORD:-$(openssl rand -hex 16)}"
  MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:-$(openssl rand -hex 16)}"
  kubectl create -n crapi secret generic crapi-credentials \
    --from-literal=DB_PASSWORD="$DB_PASSWORD" \
    --from-literal=POSTGRES_PASSWORD="$DB_PASSWORD" \
    --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" \
    --from-literal=MONGO_INITDB_ROOT_PASSWORD="$MONGO_DB_PASSWORD" \
    --from-literal=MH_MONGO_URI="admin:${MONGO_DB_PASSWORD}@mongodb:27017" \
    --from-literal=SECRET_KEY="${SECRET_KEY:-$(openssl rand -hex 32)}" \
    --from-literal=API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:-$(openssl rand -hex 16)}"
fi
kubectl apply -n crapi -f ./rbac
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
