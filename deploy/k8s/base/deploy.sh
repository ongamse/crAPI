#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n secret generic jwt-key-secret --from-file=../keys
# Credentials are generated at deploy time; none are stored in git.
# Re-use an existing crapi-credentials secret on re-deploys so data stays accessible.
if ! kubectl get -n crapi secret crapi-credentials >/dev/null 2>&1; then
  MONGO_PASSWORD="$(openssl rand -hex 16)"
  kubectl create -n crapi secret generic crapi-credentials \
    --from-literal=POSTGRES_PASSWORD="$(openssl rand -hex 16)" \
    --from-literal=MONGO_PASSWORD="${MONGO_PASSWORD}" \
    --from-literal=MONGO_URI="admin:${MONGO_PASSWORD}@mongodb:27017" \
    --from-literal=JWT_SECRET="$(openssl rand -hex 32)" \
    --from-literal=WORKSHOP_SECRET_KEY="$(openssl rand -hex 32)" \
    --from-literal=API_GATEWAY_PASSWORD="$(openssl rand -hex 16)"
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
