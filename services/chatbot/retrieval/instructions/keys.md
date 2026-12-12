## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS file. No key is committed to the
repository. If no file is supplied, the identity service generates an ephemeral RS256 key at startup.

To use your own key, generate one and place it in the `keys` folder of the deployment
(for example `/deploy/docker/keys/jwks.json`). Never commit this file.

```
# jwks key (format only - generate your own values)
{
    "keys": [
        {
            "p": "<base64url RSA prime p>",
            "kty": "RSA",
            "q": "<base64url RSA prime q>",
            "d": "<base64url RSA private exponent>",
            "e": "AQAB",
            "use": "sig",
            "kid": "<key id>",
            "qi": "<base64url CRT coefficient>",
            "dp": "<base64url d mod (p-1)>",
            "alg": "RS256",
            "dq": "<base64url d mod (q-1)>",
            "n": "<base64url RSA modulus>"
        }
    ]
}

```
