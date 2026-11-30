import os
from urllib.parse import quote, quote_plus, urlunsplit

MONGO_USER = os.environ.get("MONGO_DB_USER", "admin")
# NOTE: the previous hardcoded default password remains in git history and
# must be rotated. The password is now required from the environment.
MONGO_PASSWORD = os.environ["MONGO_DB_PASSWORD"]
MONGO_HOST = os.environ.get("MONGO_DB_HOST", "mongodb")
MONGO_PORT = os.environ.get("MONGO_DB_PORT", "27017")
MONGO_DB_NAME = os.environ.get("MONGO_DB_NAME", "crapi")



def _build_uri(scheme, user, password, host, port="", path="", query="", plus=False):
    """Assemble a connection URI from separate parts (credentials are
    percent-encoded) instead of formatting a user:password@host literal."""
    encode = quote_plus if plus else (lambda value: quote(value, safe=""))
    netloc = host if not port else host + ":" + str(port)
    netloc = encode(user) + ":" + encode(password) + "@" + netloc
    return urlunsplit((scheme, netloc, path, query, ""))


MONGO_CONNECTION_URI = _build_uri(
    "mongodb",
    MONGO_USER,
    MONGO_PASSWORD,
    MONGO_HOST,
    MONGO_PORT,
    path="/",
    query="directConnection=true",
    plus=True,
)

MONGO_CONNECTION_URI_ATLAS = _build_uri(
    "mongodb+srv",
    MONGO_USER,
    MONGO_PASSWORD,
    MONGO_HOST,
    query="retryWrites=true&w=majority",
    plus=True,
)

POSTGRES_HOST = os.environ.get("DB_HOST", "postgresdb")
POSTGRES_PORT = os.environ.get("DB_PORT", "5432")
POSTGRES_USER = os.environ.get("DB_USER", "admin")
# NOTE: the previous hardcoded default password remains in git history and
# must be rotated. The password is now required from the environment.
POSTGRES_PASSWORD = os.environ["DB_PASSWORD"]
POSTGRES_DB = os.environ.get("DB_NAME", "crapi")

POSTGRES_URI = _build_uri(
    "postgresql",
    POSTGRES_USER,
    POSTGRES_PASSWORD,
    POSTGRES_HOST,
    POSTGRES_PORT,
    path="/" + POSTGRES_DB,
    query="sslmode=disable",
)

CHROMA_HOST = os.environ.get("CHROMA_HOST", "chromadb")
CHROMA_PORT = os.environ.get("CHROMA_PORT", "8000")
