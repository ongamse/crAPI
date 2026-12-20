## JWKS json file

The JWT signing key (JWKS) is not stored in this repository. It is supplied at deployment time as a
`jwks.json` file in the `keys` folder of the deployment directory, or the identity service generates
an ephemeral RSA key at startup. The public key is available at `/.well-known/jwks.json`.

NOTE: A previously committed private key remains in git history and must be treated as compromised
and rotated.
