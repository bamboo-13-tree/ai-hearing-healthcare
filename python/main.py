from fastapi import FastAPI
from python.ai_agent.routes import router
from python.machine_learning.supervised.routes import router as ml_router

app = FastAPI(title="Hearing Healthcare API")
app.include_router(router)
app.include_router(ml_router)
