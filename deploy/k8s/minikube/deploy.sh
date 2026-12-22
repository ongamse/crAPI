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

kubectl create -n crapi secret generic jwt-key-secret --from-file=../keys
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
