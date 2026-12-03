#!/bin/bash
cd "$(dirname $0)"
kubectl create namespace crapi
#kubectl apply -f https://raw.githubusercontent.com/rancher/local-path-provisioner/master/deploy/local-path-storage.yaml

# Optional persistent JWT signing key: place jwks.json in ../keys (not committed).
# Without it the identity service generates an ephemeral key at startup.
if [ -f ../keys/jwks.json ]; then
  kubectl create -n secret generic jwt-key-secret --from-file=../keys
else
  kubectl create -n secret generic jwt-key-secret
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
