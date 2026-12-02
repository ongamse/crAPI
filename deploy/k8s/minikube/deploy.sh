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

# JWT signing key: generated per deployment, never stored in this repository.
KEYS_DIR="$(mktemp -d)"
trap 'rm -rf "$KEYS_DIR"' EXIT
../../docker/gen-jwks.sh "$KEYS_DIR"
kubectl create -n crapi secret generic jwt-key-secret --from-file=jwks.json="$KEYS_DIR/jwks.json"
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
