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
kubectl apply -n crapi -f ../base/rbac
# Generate random credentials (not stored in git). Existing secret is kept.
if ! kubectl -n crapi get secret crapi-secrets >/dev/null 2>&1; then
  kubectl create -n crapi secret generic crapi-secrets \
    --from-literal=DB_PASSWORD="$(openssl rand -hex 24)" \
    --from-literal=MONGO_DB_PASSWORD="$(openssl rand -hex 24)" \
    --from-literal=SECRET_KEY="$(openssl rand -hex 32)" \
    --from-literal=API_GATEWAY_PASSWORD="$(openssl rand -hex 24)"
fi
kubectl apply -n crapi -f ../base/mongodb
kubectl apply -n crapi -f ../base/postgres
kubectl apply -n crapi -f ../base/mailhog
kubectl apply -n crapi -f ../base/identity
kubectl apply -n crapi -f ../base/community
kubectl apply -n crapi -f ../base/workshop
kubectl apply -n crapi -f ../base/web
kubectl apply -n crapi -f ./mailhog
kubectl apply -n crapi -f ./web
