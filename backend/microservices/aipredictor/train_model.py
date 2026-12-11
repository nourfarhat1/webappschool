import joblib
import numpy as np
from sklearn.ensemble import RandomForestClassifier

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

model = RandomForestClassifier(n_estimators=50, random_state=42)
model.fit(X, y)

joblib.dump(model, "eco_model.joblib")
print("Model trained and saved as eco_model.joblib!")