## JWKS json file

The JWT signing key (a JWKS file) is not stored in the repository. It is operator-supplied at deploy time.

- The identity service loads it from `/app/keys/jwks.json` and refuses to start without it.
- It must contain exactly one RSA key with `"alg": "RS256"`, including the private key components.
- docker compose: place the file at `deploy/docker/keys/jwks.json`.
- Helm: place the file at `deploy/helm/keys/jwks.json` (or the path in `identity.jwtKeySecret.file`).
- Kubernetes: create the `jwt-key-secret` secret from the `keys` folder containing `jwks.json`.

The public part of the key is available at `/.well-known/jwks.json`.
