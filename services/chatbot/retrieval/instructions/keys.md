## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS json document.

The public key is published at `/.well-known/jwks.json`.

The private key (RSA members `d`, `p`, `q`, `dp`, `dq`, `qi`) is never stored in the repository. It is
supplied at runtime, either through the `JWKS` environment variable (base64 of the JWKS json) or by
mounting a `jwks.json` file in the `keys` folder of the deployment. When neither is provided the
identity service generates an ephemeral signing key at startup.
