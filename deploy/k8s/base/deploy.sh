#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# The JWKS signing key is never committed: place your own jwks.json in ../keys first.
[ -f ../keys/jwks.json ] || { echo "Missing ../keys/jwks.json (supply your own JWKS signing key)" >&2; exit 1; }
kubectl create -n secret generic jwt-key-secret --from-file=../keys
kubectl apply -n crapi -f ./rbac
# Credentials are never committed. Provide them from your environment / secrets manager:
#   DB_PASSWORD, MONGO_DB_PASSWORD, SECRET_KEY, API_GATEWAY_PASSWORD
kubectl create secret generic crapi-credentials -n crapi \
  --from-literal=DB_PASSWORD="${DB_PASSWORD:?Set DB_PASSWORD}" \
  --from-literal=MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:?Set MONGO_DB_PASSWORD}" \
  --from-literal=SECRET_KEY="${SECRET_KEY:?Set SECRET_KEY}" \
  --from-literal=API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:?Set API_GATEWAY_PASSWORD}"
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
