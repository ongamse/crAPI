## JWKS json file

crAPI signs its JWTs with an RSA (RS256) key supplied as a JWKS json file. No private key is
shipped with the repository. If no key is supplied, the identity service generates an ephemeral
RSA key at startup (tokens are invalidated on restart).

To use a stable key, generate your own and place it in a `keys` folder as `jwks.json` in the
deployment folder you use (for example `/deploy/docker/keys/jwks.json`). Never commit this file.

The file must be a JWKS document holding exactly one RSA key with `"alg": "RS256"`, with this
shape (the values below are placeholders, not real key material):

```
# jwks key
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
            "qi": "<base64url q inverse mod p>"
        }
    ]
}
```

The public part of the key is served at `/.well-known/jwks.json`.
