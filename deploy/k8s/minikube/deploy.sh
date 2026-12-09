#!/bin/bash

# Licensed under the Apache License, Version 2.0 (the “License”);
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#         http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an “AS IS” BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.


cd "$(dirname $0)"
# Credentials are not stored in git. Export them before running this script.
: "${DB_PASSWORD:?DB_PASSWORD must be set}" "${MONGO_DB_PASSWORD:?MONGO_DB_PASSWORD must be set}"
: "${JWT_SECRET:?JWT_SECRET must be set}" "${SECRET_KEY:?SECRET_KEY must be set}"
: "${API_GATEWAY_PASSWORD:?API_GATEWAY_PASSWORD must be set}"
kubectl create namespace crapi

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
kubectl apply -n crapi -f ../base/rbac
kubectl apply -n crapi -f ../base/mongodb
kubectl apply -n crapi -f ../base/postgres
kubectl apply -n crapi -f ../base/mailhog
kubectl apply -n crapi -f ../base/identity
kubectl apply -n crapi -f ../base/community
kubectl apply -n crapi -f ../base/workshop
kubectl apply -n crapi -f ../base/web
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./web
