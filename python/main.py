from fastapi import FastAPI
from python.ai_agent.routes import router

app = FastAPI(title="Hearing Healthcare API")
app.include_router(router)
