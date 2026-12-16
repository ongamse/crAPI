## JWKS json file

The identity service signs JWTs with an RSA key supplied at runtime (a `jwks.json` file mounted in the
`keys` folder, or the `JWKS` environment variable holding the base64 encoded file). The private key is
never stored in the repository. When no key is supplied the service generates an ephemeral RSA key.

The public key used to verify tokens is published at `/.well-known/jwks.json`, for example:

```
# jwks key (public members only)
{
    "keys": [
        {
            "kty": "RSA",
            "e": "AQAB",
            "use": "sig",
            "kid": "<key id>",
            "alg": "RS256",
            "n": "<base64url encoded RSA modulus>"
        }
    ]
}

```
