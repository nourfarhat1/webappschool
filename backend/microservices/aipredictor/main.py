import os
import socket
import logging
import threading
from contextlib import asynccontextmanager
import joblib
import numpy as np
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from sklearn.ensemble import RandomForestClassifier
import py_eureka_client.eureka_client as eureka_client

from rabbit_worker import run_rabbitmq_consumer

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("ai-predictor")
logging.getLogger("ai-predictor.rabbitmq").setLevel(logging.INFO)

MODEL_PATH = "eco_model.joblib"
BADGES = ["BRONZE", "SILVER", "GOLD"]


def train_and_save_model():
    # Features: [student_count, water_actions, waste_actions, energy_actions, avg_quiz_score]
    X = np.array([
        [25, 1, 1, 0, 50],
        [30, 2, 1, 1, 60],
        [28, 4, 3, 2, 75],
        [32, 5, 4, 3, 80],
        [24, 8, 7, 6, 92],
        [35, 10, 9, 8, 95],
    ])
    # Labels: 0 = BRONZE, 1 = SILVER, 2 = GOLD
    y = np.array([0, 0, 1, 1, 2, 2])

    clf = RandomForestClassifier(n_estimators=50, random_state=42)
    clf.fit(X, y)
    joblib.dump(clf, MODEL_PATH)
    return clf


model = train_and_save_model()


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
        data.avg_quiz_score,
    ]])
    tier_idx = int(model.predict(features)[0])
    water_saved = data.water_actions * data.student_count * 12
    waste_saved = data.waste_actions * data.student_count * 1.5

    return {
        "predicted_badge": BADGES[tier_idx],
        "estimated_water_saved_liters": water_saved,
        "estimated_waste_recycled_kg": waste_saved,
        "recommendation": "Increase WATER saving actions to maximize impact in Tunisia!",
    }


def handle_rabbit_request(payload) -> dict:
    if isinstance(payload, dict) and "student_count" in payload:
        return compute_prediction(PredictionInput(**payload))
    message = payload.get("message") if isinstance(payload, dict) else str(payload)
    logger.info("Received hello message via RabbitMQ: %s", message)
    return {"status": "ok", "message": f"Hello received: {message}"}


@asynccontextmanager
async def lifespan(app: FastAPI):
    eureka_server = os.getenv("EUREKA_SERVER", "http://localhost:8761/eureka/").rstrip("/") + "/"
    instance_host = os.getenv("INSTANCE_HOST", "localhost")
    try:
        instance_ip = socket.gethostbyname(instance_host)
    except Exception:
        instance_ip = "127.0.0.1"

    print(f"[AI-PREDICTOR] Registering with {eureka_server} (host={instance_host}, ip={instance_ip})...", flush=True)
    try:
        await eureka_client.init_async(
            eureka_server=eureka_server,
            app_name="AI-PREDICTOR",
            instance_port=8086,
            instance_host=instance_host,
            instance_ip=instance_ip,
            renewal_interval_in_secs=10,
            duration_in_secs=30,
        )
        print("[AI-PREDICTOR] Registered with Eureka successfully!", flush=True)
    except Exception as e:
        print(f"[AI-PREDICTOR] Eureka registration FAILED: {e}", flush=True)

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
    try:
        await eureka_client.stop_async()
    except Exception:
        pass


app = FastAPI(title="EcoSchool AI Predictor", lifespan=lifespan)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:4200", "http://localhost:8070", "*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
def health():
    return {"status": "UP"}


@app.get("/api/ai/hello")
def hello():
    return {"message": "Hello World from Python AI Predictor Microservice!"}


@app.post("/api/ai/predict")
def predict(data: PredictionInput):
    return compute_prediction(data)
