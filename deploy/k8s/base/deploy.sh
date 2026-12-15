#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n secret generic jwt-key-secret --from-file=../keys
kubectl apply -n crapi -f ./rbac
# Credentials are supplied via the environment and never stored in git.
kubectl create -n crapi secret generic crapi-secrets \
  --from-literal=postgres-password="${DB_PASSWORD:?Set DB_PASSWORD}" \
  --from-literal=mongo-password="${MONGO_DB_PASSWORD:?Set MONGO_DB_PASSWORD}" \
  --from-literal=workshop-secret-key="${SECRET_KEY:?Set SECRET_KEY}" \
  --from-literal=api-gateway-password="${API_GATEWAY_PASSWORD:?Set API_GATEWAY_PASSWORD}"
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
