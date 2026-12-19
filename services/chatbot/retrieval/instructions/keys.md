## JWKS json file

A custom JWKS (RS256 RSA key set) can be supplied to the identity service by placing a `jwks.json`
file in the `keys` folder of the deployment folder (for example `/deploy/docker/keys`). No key is
shipped with crAPI; if no file is supplied the identity service generates an ephemeral RS256 key at
startup. Generate your own key and never commit it.

```
# jwks key format
{
    "keys": [
        {
            "kty": "RSA",
            "alg": "RS256",
            "use": "sig",
            "kid": "<key id>",
            "n": "<base64url modulus>",
            "e": "<base64url public exponent>",
            "d": "<base64url private exponent>",
            "p": "<base64url first prime factor>",
            "q": "<base64url second prime factor>",
            "dp": "<base64url first factor CRT exponent>",
            "dq": "<base64url second factor CRT exponent>",
            "qi": "<base64url first CRT coefficient>"
        }
    ]
}
```
