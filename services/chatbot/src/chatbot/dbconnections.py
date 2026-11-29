import os

from sqlalchemy.engine import URL

MONGO_USER = os.environ.get("MONGO_DB_USER", "admin")
# No committed default: MONGO_DB_PASSWORD must be supplied via the environment
# (docker-compose / helm / services/chatbot/.env). Fail closed when unset.
# The previously committed default credential must be rotated.
MONGO_PASSWORD = os.environ.get("MONGO_DB_PASSWORD")
if not MONGO_PASSWORD:
    raise RuntimeError("MONGO_DB_PASSWORD environment variable must be set")
MONGO_HOST = os.environ.get("MONGO_DB_HOST", "mongodb")
MONGO_PORT = os.environ.get("MONGO_DB_PORT", "27017")
MONGO_DB_NAME = os.environ.get("MONGO_DB_NAME", "crapi")

# Credentials are passed as separate client parameters (never embedded in a URI).
MONGO_CLIENT_KWARGS = {
    "host": MONGO_HOST,
    "port": int(MONGO_PORT),
    "username": MONGO_USER,
    "password": MONGO_PASSWORD,
    "directConnection": True,
}

POSTGRES_HOST = os.environ.get("DB_HOST", "postgresdb")
POSTGRES_PORT = os.environ.get("DB_PORT", "5432")
POSTGRES_USER = os.environ.get("DB_USER", "admin")
# No committed default: DB_PASSWORD must be supplied via the environment
# (docker-compose / helm / services/chatbot/.env). Fail closed when unset.
# The previously committed default credential must be rotated.
POSTGRES_PASSWORD = os.environ.get("DB_PASSWORD")
if not POSTGRES_PASSWORD:
    raise RuntimeError("DB_PASSWORD environment variable must be set")
POSTGRES_DB = os.environ.get("DB_NAME", "crapi")

# Built from separate components; SQLAlchemy escapes the password safely.
POSTGRES_URL = URL.create(
    "postgresql",
    username=POSTGRES_USER,
    password=POSTGRES_PASSWORD,
    host=POSTGRES_HOST,
    port=int(POSTGRES_PORT),
    database=POSTGRES_DB,
    query={"sslmode": "disable"},
)

CHROMA_HOST = os.environ.get("CHROMA_HOST", "chromadb")
CHROMA_PORT = os.environ.get("CHROMA_PORT", "8000")
