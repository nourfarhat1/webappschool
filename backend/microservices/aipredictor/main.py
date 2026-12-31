from contextlib import asynccontextmanager
import logging
import os
import socket
import threading

logging.basicConfig(level=logging.WARNING)
logging.getLogger("ai-predictor.rabbitmq").setLevel(logging.INFO)

import joblib
import numpy as np
from fastapi import FastAPI
from pydantic import BaseModel
import py_eureka_client.eureka_client as eureka_client

from rabbit_worker import run_rabbitmq_consumer

model = joblib.load("eco_model.joblib")
BADGES = ["BRONZE", "SILVER", "GOLD"]


class PredictionInput(BaseModel):
    student_count: int
    water_actions: int
    waste_actions: int
    energy_actions: int
    avg_quiz_score: float


def compute_prediction(data: PredictionInput) -> dict:
    features = np.array([[
        data.student_count,
        data.water_actions,
        data.waste_actions,
        data.energy_actions,
        data.avg_quiz_score
    ]])
    tier_idx = int(model.predict(features)[0])
    water_saved = data.water_actions * data.student_count * 12  # est. liters saved
    waste_saved = data.waste_actions * data.student_count * 1.5  # est. kg recycled

    return {
        "predicted_badge": BADGES[tier_idx],
        "estimated_water_saved_liters": water_saved,
        "estimated_waste_recycled_kg": waste_saved,
        "recommendation": "Increase WATER saving actions to maximize impact in Tunisia!"
    }


def handle_rabbit_request(payload: dict) -> dict:
    return compute_prediction(PredictionInput(**payload))


@asynccontextmanager
async def lifespan(app: FastAPI):
    instance_host = os.getenv("AI_PREDICTOR_INSTANCE_HOST", "localhost")
    instance_ip = os.getenv("AI_PREDICTOR_INSTANCE_IP")
    if not instance_ip:
        instance_ip = (
            "127.0.0.1"
            if instance_host in ("localhost", "127.0.0.1")
            else socket.gethostbyname(instance_host)
        )
    await eureka_client.init_async(
        eureka_server=os.getenv("EUREKA_SERVER", "http://localhost:8761/eureka"),
        app_name="ai-predictor",
        instance_port=int(os.getenv("AI_PREDICTOR_INSTANCE_PORT", "8086")),
        instance_host=instance_host,
        instance_ip=instance_ip,
    )
    stop_event = threading.Event()
    consumer_thread = threading.Thread(
        target=run_rabbitmq_consumer,
        args=(stop_event, handle_rabbit_request),
        daemon=True,
        name="rabbitmq-ai-consumer",
    )
    consumer_thread.start()
    yield
    stop_event.set()


app = FastAPI(title="EcoSchool AI Predictor", lifespan=lifespan)


@app.get("/api/ai/hello")
def hello():
    return {"message": "Hello World from Python AI Predictor Microservice!"}


@app.post("/api/ai/predict")
def predict(data: PredictionInput):
    return compute_prediction(data)
