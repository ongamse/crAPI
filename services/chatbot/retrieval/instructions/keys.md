## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS json file. The key is
not stored in the repository. Generate your own RS256 key pair and provide it at deploy time
(mount it as `keys/jwks.json` in the deployment folder, or set the base64 encoded `JWKS`
environment variable).

```
# jwks key structure (values omitted)
{
    "keys": [
        {
            "kty": "RSA",
            "use": "sig",
            "alg": "RS256",
            "kid": "<key id>",
            "n": "<public modulus>",
            "e": "<public exponent>",
            "d": "<private exponent>",
            "p": "<private prime p>",
            "q": "<private prime q>",
            "dp": "<private dp>",
            "dq": "<private dq>",
            "qi": "<private qi>"
        }
    ]
}

```
