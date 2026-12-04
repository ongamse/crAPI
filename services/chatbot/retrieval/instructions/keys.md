## JWKS json file

The JWKS file holds the RSA (RS256) signing key used by the identity service. It is supplied per deployment and is not stored in the repository. The private members (`d`, `p`, `q`, `dp`, `dq`, `qi`) must be kept secret. The public members (`kty`, `n`, `e`, `use`, `alg`, `kid`) are published at `/.well-known/jwks.json`.

```
# jwks key (structure only, values are placeholders)
{
    "keys": [
        {
            "p": "<base64url private prime p>",
            "kty": "RSA",
            "q": "<base64url private prime q>",
            "d": "<base64url private exponent d>",
            "e": "AQAB",
            "use": "sig",
            "kid": "<key id>",
            "qi": "<base64url CRT coefficient qi>",
            "dp": "<base64url d mod (p-1)>",
            "alg": "RS256",
            "dq": "<base64url d mod (q-1)>",
            "n": "<base64url modulus n>"
        }
    ]
}

```
