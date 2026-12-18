## JWKS json file

The identity service signs JWTs with an RSA key (alg RS256) that is supplied
at runtime as a JWKS json file. No signing key is stored in this repository.

To use your own key, place a `jwks.json` file (a JWKS with exactly one RSA key,
including its private components) in the `keys` folder of the deployment
directory, for example `deploy/docker/keys/jwks.json`. If no file is provided,
the identity service generates an ephemeral RSA key at startup.

The public key used to verify JWTs is available at
`/.well-known/jwks.json` (served by the identity service at
`/identity/api/auth/jwks.json`).
