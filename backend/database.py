from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
import os

# Default to sqlite for local dev if minimal setup, but plan asked for Postgres.
# Using env var for flexibility.
SQLALCHEMY_DATABASE_URL = os.getenv("DATABASE_URL", "postgresql://postgres:postgres@localhost/tadipaar")

# Fallback to sqlite for simple local testing if no postgres available immediately
# SQLALCHEMY_DATABASE_URL = "sqlite:///./tadipaar.db"

engine = create_engine(
    SQLALCHEMY_DATABASE_URL
)
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
