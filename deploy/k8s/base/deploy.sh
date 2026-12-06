#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional custom signing key: place a jwks.json in ../keys. Without it the identity service
# generates an ephemeral signing key at startup.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n secret generic jwt-key-secret --from-file=../keys
else
  kubectl create -n secret generic jwt-key-secret
fi
# Credentials are not stored in the manifests. Export these before running:
#   DB_PASSWORD MONGO_DB_PASSWORD JWT_SECRET SECRET_KEY API_GATEWAY_PASSWORD
#   MECHANIC_DEFAULT_PASSWORD
kubectl create secret generic crapi-secrets -n crapi \
  --from-literal=DB_PASSWORD="${DB_PASSWORD:?DB_PASSWORD must be set}" \
  --from-literal=MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:?MONGO_DB_PASSWORD must be set}" \
  --from-literal=MH_MONGO_URI="admin:${MONGO_DB_PASSWORD}@mongodb:27017" \
  --from-literal=JWT_SECRET="${JWT_SECRET:?JWT_SECRET must be set}" \
  --from-literal=SECRET_KEY="${SECRET_KEY:?SECRET_KEY must be set}" \
  --from-literal=API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:?API_GATEWAY_PASSWORD must be set}" \
  --from-literal=MECHANIC_DEFAULT_PASSWORD="${MECHANIC_DEFAULT_PASSWORD:?MECHANIC_DEFAULT_PASSWORD must be set}"
kubectl apply -n crapi -f ./rbac
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
