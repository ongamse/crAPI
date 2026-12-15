## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS document. No key is stored in the
repository. By default the service generates an ephemeral RSA key at startup. To use a persistent key,
provide a JWKS file at runtime (never commit it): place it in the `keys` folder of the deployment
(for example `deploy/docker/keys/jwks.json`) or export `JWKS` as the base64 encoding of the file.

```
# jwks key (placeholders only; generate your own key pair)
{
    "keys": [
        {
            "kty": "RSA",
            "use": "sig",
            "alg": "RS256",
            "kid": "<key id>",
            "n": "<public modulus, base64url>",
            "e": "AQAB",
            "d": "<private exponent, base64url>",
            "p": "<prime p, base64url>",
            "q": "<prime q, base64url>",
            "dp": "<d mod (p-1), base64url>",
            "dq": "<d mod (q-1), base64url>",
            "qi": "<q^-1 mod p, base64url>"
        }
    ]
}

```
