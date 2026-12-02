#!/bin/sh
# Generates a fresh RSA (RS256) signing key for the identity service and writes
# it as a JWKS file. Usage:  ./gen-jwks.sh [output-dir]   (default: ./keys)
# The key is created per invocation and is never stored in the repository
# (the generated jwks.json is gitignored). Requires openssl and python3.
#
#  - docker compose: the output dir is mounted read-only at /app/keys.
#  - kubernetes / helm: kubectl create secret generic jwt-key-secret \
#        --from-file=jwks.json=<output-dir>/jwks.json
set -e
OUT_DIR="${1:-./keys}"
mkdir -p "$OUT_DIR"
umask 077
python3 - "$OUT_DIR/jwks.json" <<'PY'
import base64, hashlib, json, re, subprocess, sys

out_path = sys.argv[1]
pem = subprocess.run(["openssl", "genrsa", "2048"], check=True,
                     capture_output=True).stdout
text = subprocess.run(["openssl", "rsa", "-noout", "-text"], input=pem,
                      check=True, capture_output=True).stdout.decode()

fields = {}
current = None
for line in text.splitlines():
    m = re.match(r"^([A-Za-z0-9]+):\s*(.*)$", line)
    if m:
        current = m.group(1)
        fields[current] = m.group(2)
    elif current and re.match(r"^\s+[0-9a-f:]+$", line):
        fields[current] += line.strip()


def b64(name):
    raw = bytes.fromhex(fields[name].replace(":", ""))
    raw = raw.lstrip(b"\x00") or b"\x00"
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


n = b64("modulus")
jwk = {
    "kty": "RSA", "use": "sig", "alg": "RS256",
    "kid": base64.urlsafe_b64encode(hashlib.sha256(n.encode()).digest())
           .rstrip(b"=").decode(),
    "n": n, "e": "AQAB",
    "d": b64("privateExponent"), "p": b64("prime1"), "q": b64("prime2"),
    "dp": b64("exponent1"), "dq": b64("exponent2"), "qi": b64("coefficient"),
}
with open(out_path, "w") as f:
    json.dump({"keys": [jwk]}, f, indent=4)
    f.write("\n")
PY
chmod 600 "$OUT_DIR/jwks.json"
echo "Wrote $OUT_DIR/jwks.json"
