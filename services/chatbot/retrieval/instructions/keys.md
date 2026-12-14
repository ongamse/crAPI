## JWKS json file

The identity service signs JWTs with an RSA (RS256) private key that is supplied by the operator at deploy time as a
JWKS json file. The private key is never published or stored in the repository.

Generate a key with `python3 services/gen_jwks.py > jwks.json` and pass it to the deployment:

- docker compose: `JWKS_FILE=/path/to/jwks.json`
- Kubernetes: `JWKS_FILE=/path/to/jwks.json ./deploy.sh`
- Helm: `--set-file identity.jwtKeySecret.jwks=/path/to/jwks.json`

Only the public key is available to clients, at `/.well-known/jwks.json`, so that tokens can be verified.
