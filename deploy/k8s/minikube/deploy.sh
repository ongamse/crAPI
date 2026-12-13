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

# Credentials are never stored in git. Export these before running:
#   DB_PASSWORD MONGO_DB_PASSWORD JWT_SECRET SECRET_KEY API_GATEWAY_PASSWORD
#   API_PASSWORD MECHANIC_SEED_PASSWORD   (TLS_KEYSTORE_PASSWORD / TLS_KEY_PASSWORD are optional unless TLS is enabled)
for v in DB_PASSWORD MONGO_DB_PASSWORD JWT_SECRET SECRET_KEY API_GATEWAY_PASSWORD API_PASSWORD MECHANIC_SEED_PASSWORD; do
  if [ -z "${!v}" ]; then echo "Set the $v environment variable"; exit 1; fi
done
kubectl create -n crapi secret generic crapi-credentials \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=POSTGRES_PASSWORD="$DB_PASSWORD" \
  --from-literal=MONGO_DB_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=MONGO_INITDB_ROOT_PASSWORD="$MONGO_DB_PASSWORD" \
  --from-literal=MH_MONGO_URI="admin:$MONGO_DB_PASSWORD@mongodb:27017" \
  --from-literal=JWT_SECRET="$JWT_SECRET" \
  --from-literal=SECRET_KEY="$SECRET_KEY" \
  --from-literal=API_GATEWAY_PASSWORD="$API_GATEWAY_PASSWORD" \
  --from-literal=API_PASSWORD="$API_PASSWORD" \
  --from-literal=MECHANIC_SEED_PASSWORD="$MECHANIC_SEED_PASSWORD" \
  --from-literal=TLS_KEYSTORE_PASSWORD="${TLS_KEYSTORE_PASSWORD:-}" \
  --from-literal=TLS_KEY_PASSWORD="${TLS_KEY_PASSWORD:-}"

kubectl create -n crapi secret generic jwt-key-secret --from-file=../keys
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
