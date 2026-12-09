#!/bin/bash
cd "$(dirname $0)"
# Credentials are not stored in git. Export them before running this script.
: "${DB_PASSWORD:?DB_PASSWORD must be set}" "${MONGO_DB_PASSWORD:?MONGO_DB_PASSWORD must be set}"
: "${JWT_SECRET:?JWT_SECRET must be set}" "${SECRET_KEY:?SECRET_KEY must be set}"
: "${API_GATEWAY_PASSWORD:?API_GATEWAY_PASSWORD must be set}"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n crapi secret generic crapi-secrets \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=JWT_SECRET="$JWT_SECRET" \
  --from-literal=SECRET_KEY="$SECRET_KEY" \
  --from-literal=API_GATEWAY_PASSWORD="$API_GATEWAY_PASSWORD"
# Optional signing key (not stored in git): put a jwks.json in ../keys, otherwise identity generates an ephemeral key.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n crapi secret generic jwt-key-secret --from-file=../keys
else
  kubectl create -n crapi secret generic jwt-key-secret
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
