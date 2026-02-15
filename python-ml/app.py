from fastapi import FastAPI
import joblib
import numpy as np
import pandas as pd
import tensorflow as tf

app = FastAPI()

# Załaduj model, scaler i nazwy kolumn
xgb_model = joblib.load("model.pkl")
nn_model = tf.keras.models.load_model("nn_model.keras")
scaler = joblib.load("scaler.pkl")
columns = joblib.load("columns.pkl")
thresholds = joblib.load("thresholds.pkl")

def prepare_features(data: dict):
    amount = data.get("amount", 0)
    scaled_amount = scaler.transform([[amount]])[0][0]

    features = []
    for col in columns:
        if col == "scaled_amount":
            features.append(scaled_amount)
        elif col == "scaled_time":
            features.append(0.0)
        else:
            features.append(data.get(col.lower(), 0.0))

    return np.array([features])

@app.post("/predict")
def predict(data: dict):
    X = prepare_features(data)

    # XGBoost
    xgb_prob = float(xgb_model.predict_proba(X)[0][1])
    xgb_thresh = thresholds["xgboost"]

    # Neural Network
    nn_prob = float(nn_model.predict(X, verbose=0)[0][0])
    nn_thresh = thresholds["neural_network"]

    return {
        "xgboost": {
            "fraud": bool(xgb_prob >= xgb_thresh), # Dynamiczny próg
            "probability": round(xgb_prob, 4),
            "threshold_used": round(xgb_thresh, 4) # Warto to zwracać dla debugowania
        },
        "neural_network": {
            "fraud": bool(nn_prob >= nn_thresh),   # Dynamiczny próg
            "probability": round(nn_prob, 4),
            "threshold_used": round(nn_thresh, 4)  # Warto to zwracać dla debugowania
        }
    }
@app.get("/health")
def health():
    return {"status": "ok"}