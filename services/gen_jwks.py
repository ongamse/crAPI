#!/usr/bin/env python3
"""Generate a fresh RSA (RS256) private JWKS for the crAPI identity service.

Usage: ./gen_jwks.py > jwks.json

The key is generated locally with openssl and printed to stdout only. It is the
private signing key of the identity service: keep it out of version control and
supply it at run time (JWKS_FILE for docker compose / deploy.sh, --set-file
identity.jwtKeySecret.jwks=... for Helm). Needs python3 and openssl only.
"""
import base64
import hashlib
import json
import re
import subprocess
import sys


def b64url(value: int) -> str:
    raw = value.to_bytes((value.bit_length() + 7) // 8, "big")
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def main() -> int:
    pem = subprocess.run(
        ["openssl", "genrsa", "2048"], check=True, capture_output=True
    ).stdout
    text = subprocess.run(
        ["openssl", "rsa", "-noout", "-text"],
        input=pem,
        check=True,
        capture_output=True,
    ).stdout.decode()

    fields = {}
    current = None
    for line in text.splitlines():
        if line[:1] in (" ", "\t"):
            if current is not None:
                fields[current] += re.sub(r"[^0-9a-f]", "", line)
        elif ":" in line:
            current, _, rest = line.partition(":")
            fields[current] = ""
            if "(0x" in rest:
                fields[current] = rest.split("(0x")[1].rstrip(")")
                current = None

    def field(name: str) -> int:
        if not fields.get(name):
            raise SystemExit("could not parse %s from openssl output" % name)
        return int(fields[name], 16)

    n = field("modulus")
    e = field("publicExponent")
    thumbprint = json.dumps(
        {"e": b64url(e), "kty": "RSA", "n": b64url(n)},
        separators=(",", ":"),
        sort_keys=True,
    )
    kid = (
        base64.urlsafe_b64encode(hashlib.sha256(thumbprint.encode()).digest())
        .rstrip(b"=")
        .decode()
    )
    jwk = {
        "kty": "RSA",
        "use": "sig",
        "alg": "RS256",
        "kid": kid,
        "n": b64url(n),
        "e": b64url(e),
        "d": b64url(field("privateExponent")),
        "p": b64url(field("prime1")),
        "q": b64url(field("prime2")),
        "dp": b64url(field("exponent1")),
        "dq": b64url(field("exponent2")),
        "qi": b64url(field("coefficient")),
    }
    json.dump({"keys": [jwk]}, sys.stdout, indent=4)
    sys.stdout.write("\n")
    return 0


if __name__ == "__main__":
    sys.exit(main())
