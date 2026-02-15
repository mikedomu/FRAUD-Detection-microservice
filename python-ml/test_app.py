from fastapi.testclient import TestClient
from app import app

client = TestClient(app)

def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}

def test_predict_not_fraud():
    data = {
        "amount": 10.0,
        "v1": 0.0, "v2": 0.0, "v3": 0.0, "v4": 0.0,
        "v5": 0.0, "v6": 0.0, "v7": 0.0, "v8": 0.0,
        "v9": 0.0, "v10": 0.0, "v11": 0.0, "v12": 0.0,
        "v13": 0.0, "v14": 0.0, "v15": 0.0, "v16": 0.0,
        "v17": 0.0, "v18": 0.0, "v19": 0.0, "v20": 0.0,
        "v21": 0.0, "v22": 0.0, "v23": 0.0, "v24": 0.0,
        "v25": 0.0, "v26": 0.0, "v27": 0.0, "v28": 0.0
    }
    response = client.post("/predict", json=data)
    assert response.status_code == 200
    result = response.json()
    
    # Testy dla XGBoost
    assert "xgboost" in result
    assert "fraud" in result["xgboost"]
    assert "probability" in result["xgboost"]
    assert isinstance(result["xgboost"]["fraud"], bool)
    assert 0.0 <= result["xgboost"]["probability"] <= 1.0

    # Testy dla Sieci Neuronowej
    assert "neural_network" in result
    assert "fraud" in result["neural_network"]
    assert "probability" in result["neural_network"]
    assert isinstance(result["neural_network"]["fraud"], bool)
    assert 0.0 <= result["neural_network"]["probability"] <= 1.0

def test_predict_missing_fields():
    data = {"amount": 100.0}
    response = client.post("/predict", json=data)
    assert response.status_code == 200
    result = response.json()
    assert "xgboost" in result
    assert "neural_network" in result