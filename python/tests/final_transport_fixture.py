"""Test-only loopback HTTP fault fixture. Run with Uvicorn on port 8000."""
import asyncio
from fastapi import FastAPI

app = FastAPI()
states = {}


@app.post("/internal/ml/{kind}")
async def simulate(kind: str, body: dict):
    request_id = body["request_id"]
    mode = body["input_data"]["mode"]
    states[(request_id, kind)] = "RUNNING"
    if mode == "cancel":
        await asyncio.sleep(4)
    elif mode == "timeout":
        # Work completes before the real Java 130s HTTP response deadline.
        # Only response delivery is deliberately delayed beyond it.
        await asyncio.sleep(120)
    states[(request_id, kind)] = "FINISHED"
    if mode == "timeout":
        await asyncio.sleep(15)
    return {"fixture": "finished"}


@app.get("/internal/ml/status/{request_id}/{kind}")
async def status(request_id: str, kind: str):
    return {"request_id": request_id, "state": states.get((request_id, kind), "UNKNOWN")}
