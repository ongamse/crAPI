#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi

# Credentials are supplied via the environment; nothing is stored in the repo.
: "${DB_PASSWORD:?Set DB_PASSWORD}"
: "${MONGO_DB_PASSWORD:?Set MONGO_DB_PASSWORD}"
: "${SECRET_KEY:?Set SECRET_KEY}"
kubectl create -n crapi secret generic postgres-secret --from-literal=POSTGRES_PASSWORD="$DB_PASSWORD"
kubectl create -n crapi secret generic mongodb-secret --from-literal=MONGO_INITDB_ROOT_PASSWORD="$MONGO_DB_PASSWORD"
kubectl create -n crapi secret generic mailhog-secret --from-literal=MH_MONGO_URI="admin:${MONGO_DB_PASSWORD}@mongodb:27017"
kubectl create -n crapi secret generic crapi-identity-secret --from-literal=DB_PASSWORD="$DB_PASSWORD"
kubectl create -n crapi secret generic crapi-community-secret --from-literal=DB_PASSWORD="$DB_PASSWORD" --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD"
kubectl create -n crapi secret generic crapi-workshop-secret --from-literal=DB_PASSWORD="$DB_PASSWORD" --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" --from-literal=SECRET_KEY="$SECRET_KEY"
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional operator-supplied JWKS (../keys/jwks.json, never committed); otherwise identity generates an ephemeral key.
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
