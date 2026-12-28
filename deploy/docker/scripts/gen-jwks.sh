#!/bin/sh
# Generates a fresh RS256 RSA signing key as a JWKS file (with private components).
# Usage: gen-jwks.sh [output-path]   (default: ../keys/jwks.json, git-ignored)
# The output contains private key material: never commit it.
set -e

OUT="${1:-$(dirname "$0")/../keys/jwks.json}"
TMP_KEY="$(mktemp)"
trap 'rm -f "$TMP_KEY"' EXIT

openssl genrsa -out "$TMP_KEY" 2048 2>/dev/null
mkdir -p "$(dirname "$OUT")"
umask 077
openssl rsa -in "$TMP_KEY" -noout -text 2>/dev/null | python3 -c '
import base64, hashlib, json, re, sys

text = sys.stdin.read()
fields = {"modulus": "n", "privateExponent": "d", "prime1": "p", "prime2": "q",
          "exponent1": "dp", "exponent2": "dq", "coefficient": "qi"}
out = {}
for name, short in fields.items():
    m = re.search(r"^" + name + r":\s*\n((?:[ \t]+[0-9a-f]{2}(?::[0-9a-f]{2})*:?[ \t]*\n)+)", text, re.M)
    raw = bytes.fromhex(re.sub(r"[^0-9a-f]", "", m.group(1)))
    raw = raw.lstrip(b"\x00") or b"\x00"
    out[short] = base64.urlsafe_b64encode(raw).rstrip(b"=").decode()
kid = base64.urlsafe_b64encode(hashlib.sha256(out["n"].encode()).digest()).rstrip(b"=").decode()
key = dict(kty="RSA", alg="RS256", use="sig", kid=kid, e="AQAB", **out)
json.dump({"keys": [key]}, sys.stdout, indent=4)
' > "$OUT"
echo "Wrote $OUT"
