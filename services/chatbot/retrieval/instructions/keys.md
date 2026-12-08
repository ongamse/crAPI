## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS json file (`jwks.json`).
No key is shipped with crAPI and private key parameters must never be committed or shared.

Supply your own key by reference:

- Docker compose: put your `jwks.json` in `deploy/docker/keys/` (mounted at `/app/keys/jwks.json`).
- Any deployment: set the `JWKS` environment variable to the base64 encoded content of your `jwks.json`.
- Kubernetes: create a Secret with the key `jwks.json` and mount it at `/app/keys`
  (Helm: set `identity.jwtKeySecret.existingSecret`).

The JWKS must contain exactly one RSA key with `"alg": "RS256"`. The public part is served at
`/.well-known/jwks.json`.
