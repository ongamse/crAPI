#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi

# Credentials are supplied at deploy time from the environment; none are stored in git.
: "${DB_PASSWORD:?Set DB_PASSWORD}"
: "${MONGO_DB_PASSWORD:?Set MONGO_DB_PASSWORD}"
: "${JWT_SECRET:?Set JWT_SECRET}"
: "${SECRET_KEY:?Set SECRET_KEY}"
: "${API_GATEWAY_PASSWORD:?Set API_GATEWAY_PASSWORD}"
kubectl create -n crapi secret generic crapi-credentials \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=POSTGRES_PASSWORD="$DB_PASSWORD" \
  --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=MONGO_INITDB_ROOT_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=MH_MONGO_URI="admin:${MONGO_DB_PASSWORD}@mongodb:27017" \
  --from-literal=JWT_SECRET="$JWT_SECRET" \
  --from-literal=SECRET_KEY="$SECRET_KEY" \
  --from-literal=API_GATEWAY_PASSWORD="$API_GATEWAY_PASSWORD"
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional: set JWKS_FILE to a JWKS json file to use a fixed signing key (never commit it).
# Otherwise the identity service generates an ephemeral key at startup.
if [ -n "${JWKS_FILE:-}" ]; then
  kubectl create -n crapi secret generic jwt-key-secret --from-file=jwks.json="$JWKS_FILE"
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
