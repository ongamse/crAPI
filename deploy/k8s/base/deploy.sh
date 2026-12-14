#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Private JWKS for the identity service (never committed): JWKS_FILE=/path/to/jwks.json ./deploy.sh (see services/gen_jwks.py)
kubectl create -n crapi secret generic jwt-key-secret --from-file=jwks.json="${JWKS_FILE:?set JWKS_FILE to a private jwks.json}"
kubectl create -n crapi secret generic crapi-mongodb-credentials --from-literal=MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:?set MONGO_DB_PASSWORD}"
kubectl create -n crapi secret generic crapi-postgres-credentials --from-literal=DB_PASSWORD="${DB_PASSWORD:?set DB_PASSWORD}"
kubectl create -n crapi secret generic crapi-gateway-credentials --from-literal=API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:?set API_GATEWAY_PASSWORD}"
kubectl create -n crapi secret generic crapi-workshop-secrets \
  --from-literal=SECRET_KEY="${SECRET_KEY:?set SECRET_KEY}" \
  --from-literal=MECHANIC_SEED_PASSWORD="${MECHANIC_SEED_PASSWORD:-}"
# Optional TLS private key (never committed). Needed only when TLS_ENABLED=true in the configmaps:
#   TLS_KEY_FILE=/path/to/server.key ./deploy.sh   (see services/gencert.sh)
if [ -n "${TLS_KEY_FILE:-}" ]; then
  kubectl create -n crapi secret generic crapi-tls-key --from-file=server.key="${TLS_KEY_FILE}"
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
