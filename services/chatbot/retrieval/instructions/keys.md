## JWKS json file

The identity service signs JWTs with an RSA (RS256) key supplied as a JWKS document. No key is
stored in the repository. Supply your own JWKS through the `JWKS` environment variable (base64
encoded) or by mounting a `jwks.json` file into the `keys` folder of your deployment. If neither is
provided the identity service generates an ephemeral key at startup.

The structure of the file is shown below. Replace each placeholder with your own generated key
material and keep the private members (`d`, `p`, `q`, `dp`, `dq`, `qi`) secret.

```
# jwks key
{
    "keys": [
        {
            "p": "<PRIVATE_RSA_PRIME_P>",
            "kty": "RSA",
            "q": "<PRIVATE_RSA_PRIME_Q>",
            "d": "<PRIVATE_RSA_EXPONENT_D>",
            "e": "<PUBLIC_EXPONENT>",
            "use": "sig",
            "kid": "<KEY_ID>",
            "qi": "<PRIVATE_CRT_COEFFICIENT>",
            "dp": "<PRIVATE_EXPONENT_DP>",
            "alg": "RS256",
            "dq": "<PRIVATE_EXPONENT_DQ>",
            "n": "<PUBLIC_MODULUS>"
        }
    ]
}

```
