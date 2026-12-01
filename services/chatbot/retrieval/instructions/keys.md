## JWKS json file

crAPI signs JWTs with an RS256 key supplied at deployment time as a `jwks.json` file in the `keys` folder of each deployment folder. The private key is deployment specific and is not documented here.

The public part of the key is published at `/.well-known/jwks.json`.
