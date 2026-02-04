from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from . import models, database, endpoints

# Create tables
models.Base.metadata.create_all(bind=database.engine)

app = FastAPI(title="Tadipaar API", version="0.1.0")

# CORS Middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"], # In prod, specify ["http://localhost:3001"]
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(endpoints.router, prefix="/api/v1", tags=["core"])

@app.get("/")
async def root():
    return {"message": "Tadipaar API is running", "status": "ok"}

@app.get("/health")
async def health_check():
    return {"status": "healthy"}
