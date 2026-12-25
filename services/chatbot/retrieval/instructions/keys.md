## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS json file (single RS256 key, `use: sig`).
The key material is not stored in this repository. Provide your own by adding a *jwks.json* file in the *keys*
folder of the deployment folder (for example `/deploy/docker/keys`). If none is provided, the identity service
generates an ephemeral key at startup.

The format is:

```
{
    "keys": [
        {
            "kty": "RSA",
            "alg": "RS256",
            "use": "sig",
            "kid": "<key id>",
            "n": "<public modulus>",
            "e": "<public exponent>",
            "d": "<private exponent>",
            "p": "<prime p>",
            "q": "<prime q>",
            "dp": "<d mod (p-1)>",
            "dq": "<d mod (q-1)>",
            "qi": "<q^-1 mod p>"
        }
    ]
}
```

The public part of the key is served at `/.well-known/jwks.json`.
