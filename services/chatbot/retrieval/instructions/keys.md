## JWKS json file

The identity service signs JWTs with an RSA key (RS256) that is provided as a JWKS json file. No key is committed to the repository.

A custom key can be supplied with a `jwks.json` file in the `keys` folder of a deployment folder (for example `deploy/docker/keys/jwks.json`), or with the `JWKS` environment variable (base64 encoded JWKS json). If no key is supplied, the identity service generates an ephemeral key at startup.

The JWKS json file must contain exactly one RSA key in this format (values are placeholders, generate your own key):

```
{
    "keys": [
        {
            "kty": "RSA",
            "use": "sig",
            "alg": "RS256",
            "kid": "<key id>",
            "n": "<base64url modulus>",
            "e": "<base64url public exponent>",
            "d": "<base64url private exponent>",
            "p": "<base64url prime p>",
            "q": "<base64url prime q>",
            "dp": "<base64url d mod (p-1)>",
            "dq": "<base64url d mod (q-1)>",
            "qi": "<base64url q^-1 mod p>"
        }
    ]
}
```
