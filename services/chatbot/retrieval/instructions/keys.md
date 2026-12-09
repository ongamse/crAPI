## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS file. The key is not stored in
the repository. To provide your own, generate an RSA key pair (RS256, `use: sig`) as a JWKS
document with exactly one key, and place it at `keys/jwks.json` in the deployment folder (for
example `deploy/docker/keys/jwks.json`), or set the `JWKS` environment variable to the base64
encoding of that JSON. If none is provided, the identity service generates an ephemeral key at
startup.
