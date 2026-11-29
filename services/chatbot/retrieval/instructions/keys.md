## JWKS json file

crAPI does not ship a JWT signing key. If no key is supplied, the identity service generates an ephemeral RSA key (RS256) at start-up.

To use a persistent key, generate your own RSA key pair and provide it as a JWKS json file named `jwks.json` in the `keys` folder of the deployment (for example `deploy/docker/keys/jwks.json`), or set the `JWKS` environment variable to the base64 encoded JWKS json. Keep this file out of version control: it contains private key members.

```
# jwks key format (values are placeholders, generate your own key)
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
            "p": "<prime p>",
            "q": "<prime q>",
            "dp": "<d mod (p-1)>",
            "dq": "<d mod (q-1)>",
            "qi": "<q^-1 mod p>"
        }
    ]
}
```
