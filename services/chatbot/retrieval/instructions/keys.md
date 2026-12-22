## JWKS json file

The identity service signs JWTs with an RSA (RS256) key supplied as a JWKS file named `jwks.json`.
No key ships with crAPI: generate your own and mount it (see docs/setup.md). Never commit it.

```
# jwks key (placeholder values only)
{
    "keys": [
        {
            "kty": "RSA",
            "alg": "RS256",
            "use": "sig",
            "kid": "<key id>",
            "e": "<public exponent>",
            "n": "<public modulus>",
            "d": "<private exponent - keep secret>",
            "p": "<private prime p - keep secret>",
            "q": "<private prime q - keep secret>",
            "dp": "<private - keep secret>",
            "dq": "<private - keep secret>",
            "qi": "<private - keep secret>"
        }
    ]
}

```
