## JWKS json file

The identity service signs JWTs with an RSA key supplied as a JWKS json file
(one RS256 key, including its private components). No key is committed to the
repository.

- Docker: place `jwks.json` in `deploy/docker/keys`
- Helm: place `jwks.json` in `deploy/helm/keys`
- Kubernetes: place `jwks.json` in `deploy/k8s/keys`
- Local identity service: place `jwks.json` next to `services/identity/.env`,
  or set the `JWKS` environment variable to the base64 encoded file.

If no key is supplied, the identity service generates an ephemeral RSA key at
startup. The public part is served at `/.well-known/jwks.json`.

Expected format (values omitted on purpose):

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
            "qi": "<q inverse mod p>"
        }
    ]
}
```
