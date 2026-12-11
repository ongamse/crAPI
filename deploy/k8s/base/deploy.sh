#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional: supply your own JWKS by placing it in ../keys/jwks.json. No key is committed;
# when absent the identity service generates an ephemeral signing key at startup.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n crapi secret generic jwt-key-secret --from-file=../keys
fi
kubectl apply -n crapi -f ./rbac
# Credentials are generated at deploy time; nothing secret is committed.
# To use your own values, create the crapi-credentials secret before running this script.
kubectl get secret crapi-credentials -n crapi >/dev/null 2>&1 || kubectl create secret generic crapi-credentials -n crapi \
  --from-literal=DB_PASSWORD="$(openssl rand -hex 16)" \
  --from-literal=MONGO_DB_PASSWORD="$(openssl rand -hex 16)" \
  --from-literal=API_GATEWAY_PASSWORD="$(openssl rand -hex 16)" \
  --from-literal=SECRET_KEY="$(openssl rand -hex 32)"
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
