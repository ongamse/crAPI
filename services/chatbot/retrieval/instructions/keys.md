## JWKS json file

crAPI signs its JWTs with an RSA key supplied as a JWKS document (RS256, a single key).
The private key is not shipped in this repository.

To use a persistent key, create a `jwks.json` file containing one RSA JWK with
`"alg": "RS256"` and `"use": "sig"` (including its private components) and place it in the
`keys` folder of your deployment, for example `deploy/docker/keys/jwks.json`. Keep this file out
of version control. If no key is supplied, the identity service generates an ephemeral key on
startup, so tokens become invalid after a restart.

The public key used to verify tokens is available at `/.well-known/jwks.json`.
