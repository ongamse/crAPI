## JWKS json file

The identity service signs JWTs (RS256) with an RSA key that is loaded at runtime from a JWKS file.
No signing key is shipped in the repository or in the docker images, and the chatbot does not hold
or disclose key material.

A custom key can be supplied as a *jwks.json* file containing a single RS256 RSA private JWK
(the JSON Web Key Set format with the `keys` array):

- Generate a fresh key with `deploy/docker/gen-jwks.sh`, which writes `jwks.json` into `deploy/docker/keys`.
- Docker compose mounts that folder read-only at `/app/keys` in the identity container.
- On Kubernetes or Helm, create the `jwt-key-secret` secret from the file; it is mounted at `/app/keys`.
- The identity service refuses to start when no key is provided.

The public key used to verify JWTs is available at `/.well-known/jwks.json`.
