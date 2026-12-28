## JWKS json file

The identity service signs JWTs (RS256) with an RSA key supplied at runtime as a JWKS
file (`jwks.json`). The file contains private key components and is never committed to
the repository; the operator generates it and mounts it into the identity container at
`/app/keys/jwks.json`.

```
# jwks key (placeholder - generate your own RSA key pair; do not commit the result)
{
    "keys": [
        {
            "kty": "RSA",
            "alg": "RS256",
            "use": "sig",
            "kid": "<key id>",
            "n": "<base64url modulus>",
            "e": "AQAB",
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

The public part of the key is served by the identity service at
`/.well-known/jwks.json`.
