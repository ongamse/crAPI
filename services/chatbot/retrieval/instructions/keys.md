## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS document.
The private key is not stored in this repository. Provide it at deploy time as
a base64 encoded `JWKS` environment variable, or as a mounted secret file at
`/app/keys/jwks.json` (Kubernetes secret `jwt-key-secret`). If none is
provided, the identity service generates an ephemeral signing key at startup.

The public key is available at `/.well-known/jwks.json`.
