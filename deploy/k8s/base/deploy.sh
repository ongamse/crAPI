#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n secret generic jwt-key-secret --from-file=../keys
# Credentials are not committed. Export these before running this script.
: "${DB_PASSWORD:?Set DB_PASSWORD}" "${MONGO_DB_PASSWORD:?Set MONGO_DB_PASSWORD}" \
  "${JWT_SECRET:?Set JWT_SECRET}" "${SECRET_KEY:?Set SECRET_KEY}" \
  "${API_GATEWAY_PASSWORD:?Set API_GATEWAY_PASSWORD}" "${SEED_MECHANIC_PASSWORD:?Set SEED_MECHANIC_PASSWORD}"
kubectl create secret generic crapi-credentials -n crapi \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=JWT_SECRET="$JWT_SECRET" \
  --from-literal=SECRET_KEY="$SECRET_KEY" \
  --from-literal=API_GATEWAY_PASSWORD="$API_GATEWAY_PASSWORD" \
  --from-literal=SEED_MECHANIC_PASSWORD="$SEED_MECHANIC_PASSWORD"
kubectl apply -n crapi -f ./rbac
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
