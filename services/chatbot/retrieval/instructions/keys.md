## JWKS json file

The identity service signs JWTs with an RS256 key supplied as a JWKS file. The private key is not stored in the repository.

- To use your own key, place a `jwks.json` containing a single RS256 RSA key in the `keys` folder of the deployment (for example `deploy/docker/keys`). It is mounted into the identity service at runtime.
- If no key is provided, the identity service generates an ephemeral RS256 key at startup.
- The public key is always available from `/.well-known/jwks.json`.
