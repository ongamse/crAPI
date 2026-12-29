## JWKS json file

The identity service signs JWTs with an RS256 key. No private key is shipped with crAPI.

By default the identity service generates a fresh RSA key pair at startup. To use a fixed key,
generate your own JWKS file (a single RSA key with `"alg": "RS256"` and `"use": "sig"`, for example
with `jose jwk gen` or the nimbus-jose-jwt `RSAKeyGenerator`) and place it at `keys/jwks.json` in
the deployment folder, for example `/deploy/docker/keys/jwks.json`. The file contains private key
material, so never commit it to version control.

The public part of the key is always available at `/.well-known/jwks.json`.
