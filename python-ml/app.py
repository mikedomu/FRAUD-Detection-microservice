from fastapi import FastAPI
import joblib
import numpy as np
import pandas as pd

app = FastAPI()

# Załaduj model, scaler i nazwy kolumn
model = joblib.load("model.pkl")
scaler = joblib.load("scaler.pkl")
columns = joblib.load("columns.pkl")

@app.post("/predict")
def predict(data: dict):
    # Wyciągnij amount i czas (surowe wartości)
    amount = data.get("amount", 0)
    
    # Przeskaluj amount (tak jak w treningu)
    scaled_amount = scaler.transform([[amount]])[0][0]
    
    # Zbuduj wektor cech
    features = []
    for col in columns:
        if col == "scaled_amount":
            features.append(scaled_amount)
        elif col == "scaled_time":
            features.append(0.0)  # domyślnie 0 bo nie znamy czasu
        else:
            # v1-v28
            features.append(data.get(col.lower(), 0.0))
    
    # Predykcja
    X = np.array([features])
    probability = model.predict_proba(X)[0][1]
    is_fraud = bool(probability >= 0.5)
    
    return {
        "fraud": is_fraud,
        "probability": round(float(probability), 4)
    }

@app.get("/health")
def health():
    return {"status": "ok"}