#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi

# Generate random credentials for this deployment. They live only in the
# cluster Secret and are never stored in this repository.
gen() { openssl rand -hex 16; }
DB_PW="$(gen)"
MONGO_PW="$(gen)"
kubectl create -n crapi secret generic crapi-secrets \
  --from-literal=DB_PASSWORD="$DB_PW" \
  --from-literal=POSTGRES_PASSWORD="$DB_PW" \
  --from-literal=MONGO_DB_PASSWORD="$MONGO_PW" \
  --from-literal=MONGO_INITDB_ROOT_PASSWORD="$MONGO_PW" \
  --from-literal=SECRET_KEY="$(gen)" \
  --from-literal=API_GATEWAY_PASSWORD="$(gen)" \
  --from-literal=MECHANIC_SEED_PASSWORD="$(gen)"
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

kubectl create -n secret generic jwt-key-secret --from-file=../keys
kubectl apply -n crapi -f ./rbac
kubectl apply -n crapi -f ./mongodb
kubectl apply -n crapi -f ./postgres
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./identity
kubectl apply -n crapi -f ./community
kubectl apply -n crapi -f ./workshop
kubectl apply -n crapi -f ./web
kubectl apply -n crapi -f ./chatbot
