from contextlib import asynccontextmanager
import joblib
import numpy as np
from fastapi import FastAPI
from pydantic import BaseModel
import py_eureka_client.eureka_client as eureka_client

model = joblib.load("eco_model.joblib")
BADGES = ["BRONZE", "SILVER", "GOLD"]

@asynccontextmanager
async def lifespan(app: FastAPI):
    await eureka_client.init_async(
        eureka_server="http://192.168.208.1:8761/eureka",
        app_name="ai-predictor",
        instance_port=8086,
        instance_host="localhost",
        instance_ip="127.0.0.1",
    )
    yield

app = FastAPI(title="EcoSchool AI Predictor", lifespan=lifespan)

class PredictionInput(BaseModel):
    student_count: int
    water_actions: int
    waste_actions: int
    energy_actions: int
    avg_quiz_score: float

@app.get("/api/ai/hello")
def hello():
    return {"message": "Hello World from Python AI Predictor Microservice!"}

@app.post("/api/ai/predict")
def predict(data: PredictionInput):
    features = np.array([[
        data.student_count,
        data.water_actions,
        data.waste_actions,
        data.energy_actions,
        data.avg_quiz_score
    ]])
    tier_idx = int(model.predict(features)[0])
    water_saved = data.water_actions * data.student_count * 12  # est. liters saved
    waste_saved = data.waste_actions * data.student_count * 1.5 # est. kg recycled

    return {
        "predicted_badge": BADGES[tier_idx],
        "estimated_water_saved_liters": water_saved,
        "estimated_waste_recycled_kg": waste_saved,
        "recommendation": "Increase WATER saving actions to maximize impact in Tunisia!"
    }