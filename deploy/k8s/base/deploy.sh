#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n secret generic jwt-key-secret --from-file=../keys
kubectl apply -n crapi -f ./rbac
# Generate random credentials (not stored in git). Existing secret is kept.
if ! kubectl -n crapi get secret crapi-secrets >/dev/null 2>&1; then
  kubectl create -n crapi secret generic crapi-secrets \
    --from-literal=DB_PASSWORD="$(openssl rand -hex 24)" \
    --from-literal=MONGO_DB_PASSWORD="$(openssl rand -hex 24)" \
    --from-literal=SECRET_KEY="$(openssl rand -hex 32)" \
    --from-literal=API_GATEWAY_PASSWORD="$(openssl rand -hex 24)"
fi
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
