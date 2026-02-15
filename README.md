# Fraud Detection Microservice

Real-time credit card fraud detection system using microservice architecture. Two ML models — **XGBoost** and a **Deep Neural Network** — analyze each transaction simultaneously, with a dashboard showing side-by-side comparison of their predictions.

![Java](https://img.shields.io/badge/Java-17-orange) ![Python](https://img.shields.io/badge/Python-3.10-blue) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-green) ![FastAPI](https://img.shields.io/badge/FastAPI-0.115-teal) ![Docker](https://img.shields.io/badge/Docker-Compose-blue) ![XGBoost](https://img.shields.io/badge/XGBoost-2.1-red) ![TensorFlow](https://img.shields.io/badge/TensorFlow-2.20-orange)

---

## Architecture

```
┌──────────────┐       ┌────────────────────┐       ┌─────────────────────────┐
│              │       │                    │       │                         │
│   Frontend   │──────▶│   Java API         │──────▶│   Python ML Service     │
│   (:3000)    │◀──────│   Spring Boot      │◀──────│   FastAPI               │
│              │       │   (:8080)          │       │   (:8001)               │
└──────────────┘       └────────────────────┘       └─────────────────────────┘
  Dashboard UI          Transaction history           XGBoost model
  Model comparison      Stats aggregation             Neural Network model
  JSON input            Error handling                 Feature scaling
                                                      Threshold-based detection
```

**Flow:** User submits transaction JSON → Java API forwards to Python ML service → both models return fraud probabilities → Java determines final decision (BLOCKED if either model flags fraud) → frontend displays side-by-side comparison.

---

## Quick Start

### Prerequisites

- **Docker Desktop** installed and running
- **Git**
- [Kaggle Credit Card Fraud Dataset](https://www.kaggle.com/datasets/mlg-ulb/creditcardfraud) (`creditcard.csv`)

### Setup

```bash
git clone https://github.com/mikedomu/FRAUD-Detection-microservice.git
cd FRAUD-Detection-microservice
```

**Generate ML models** (one-time setup):

1. Place `creditcard.csv` in `python-ml/data/`
2. Open and run `python-ml/save_model.ipynb` (requires Python 3.10 with dependencies from `requirements.txt`)
3. This generates: `model.pkl`, `nn_model.keras`, `scaler.pkl`, `columns.pkl`, `thresholds.pkl`

**Start the application:**

```bash
docker-compose up --build
```

| Service                | URL                                   |
| ---------------------- | ------------------------------------- |
| **Frontend Dashboard** | http://localhost:3000                 |
| Java API               | http://localhost:8080/swagger-ui.html |
| Python ML Docs         | http://localhost:8001/docs            |

---

## Frontend Dashboard

The dashboard provides three ways to test the system:

- **Check Transaction** — paste any transaction JSON and submit
- **Test Fraud Transaction** — pre-filled known fraud data for demo
- **Random Transaction** — generates random feature values

Each submission shows:

- **XGBoost** prediction with probability, threshold, and visual bar
- **Neural Network** prediction with probability, threshold, and visual bar
- **Final decision** (APPROVED/BLOCKED)
- **Transaction history** table with results from both models

---

## API Endpoints

### `POST /api/transaction`

Submit a transaction for fraud analysis.

**Request:**

```json
{
  "amount": 149.99,
  "v1": -1.35,
  "v2": 1.19,
  "v3": 0.73,
  "v4": 0.0,
  "v5": 0.0,
  "v6": 0.0,
  "v7": 0.0,
  "v8": 0.0,
  "v9": 0.0,
  "v10": 0.0,
  "v11": 0.0,
  "v12": 0.0,
  "v13": 0.0,
  "v14": 0.0,
  "v15": 0.0,
  "v16": 0.0,
  "v17": 0.0,
  "v18": 0.0,
  "v19": 0.0,
  "v20": 0.0,
  "v21": 0.0,
  "v22": 0.0,
  "v23": 0.0,
  "v24": 0.0,
  "v25": 0.0,
  "v26": 0.0,
  "v27": 0.0,
  "v28": 0.0
}
```

**Response:**

```json
{
  "id": 1,
  "amount": 149.99,
  "xgboost": {
    "fraud": false,
    "probability": 0.1402,
    "threshold_used": 0.6639
  },
  "neural_network": {
    "fraud": false,
    "probability": 0.0,
    "threshold_used": 0.6353
  },
  "status": "APPROVED",
  "timestamp": "2026-02-14T14:21:58.507660"
}
```

### `GET /api/transactions`

Returns history of all checked transactions.

### `GET /api/stats`

Returns aggregated statistics: total checked, approved, blocked, fraud rate.

---

## ML Models

Both models trained on the [Kaggle Credit Card Fraud Detection](https://www.kaggle.com/datasets/mlg-ulb/creditcardfraud) dataset (284,807 transactions, 492 frauds — highly imbalanced).

### Data Preprocessing

- `Amount` and `Time` scaled with `StandardScaler`
- Class imbalance handled with **SMOTE** oversampling
- 80/20 stratified train/test split

### XGBoost

- 100 estimators, logloss metric, random_state=42
- Decision threshold: **0.6639** (optimized for ≥85% recall)
- Precision: 80.65% at 85% recall

### Deep Neural Network (Keras)

- Dense(32, ReLU) → Dropout(0.2) → Dense(16, ReLU) → Dense(1, Sigmoid)
- Adam optimizer (lr=0.001), binary crossentropy
- EarlyStopping on val_loss (patience=6)
- Decision threshold: **0.6353** (optimized for ≥85% recall)
- Precision: 50.91% at 85.71% recall

### Decision Logic

A transaction is **BLOCKED** if **either** model flags it as fraud. This conservative approach prioritizes catching fraudulent transactions at the cost of slightly more false positives.

---

## Project Structure

```
FRAUD-Detection-microservice/
├── frontend/
│   ├── index.html               # Dashboard UI
│   └── Dockerfile
├── java-api/
│   ├── src/main/java/com/fraud/java_api/
│   │   ├── JavaApiApplication.java
│   │   ├── TransactionController.java   # REST endpoints
│   │   ├── TransactionRequest.java      # Request model (29 fields)
│   │   ├── FraudDetectionService.java   # Calls Python ML service
│   │   └── AppConfig.java              # RestTemplate bean
│   ├── src/test/java/com/fraud/java_api/
│   │   └── JavaApiApplicationTests.java # 3 JUnit tests
│   ├── Dockerfile
│   └── pom.xml
├── python-ml/
│   ├── app.py                   # FastAPI with /predict and /health
│   ├── save_model.ipynb         # Model training notebook
│   ├── test_app.py              # 3 pytest tests
│   ├── requirements.txt
│   └── Dockerfile
├── docker-compose.yml
├── .gitignore
└── README.md
```

---

## Testing

**Python** (3 tests):

```bash
cd python-ml
pytest test_app.py -v
```

**Java** (3 tests):

```bash
cd java-api
./mvnw clean test
```

---

## Example curl Commands

**Normal transaction:**

```bash
curl -X POST http://localhost:8080/api/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 149.99,
    "v1": -1.35, "v2": 1.19, "v3": 0.73,
    "v4": 0, "v5": 0, "v6": 0, "v7": 0, "v8": 0,
    "v9": 0, "v10": 0, "v11": 0, "v12": 0, "v13": 0,
    "v14": 0, "v15": 0, "v16": 0, "v17": 0, "v18": 0,
    "v19": 0, "v20": 0, "v21": 0, "v22": 0, "v23": 0,
    "v24": 0, "v25": 0, "v26": 0, "v27": 0, "v28": 0
  }'
```

**Fraudulent transaction:**

```bash
curl -X POST http://localhost:8080/api/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 2125.87,
    "v1": -2.31, "v2": 2.76, "v3": -3.55, "v4": 2.46,
    "v5": -1.43, "v6": -1.01, "v7": -3.21, "v8": 1.12,
    "v9": -2.45, "v10": -5.05, "v11": 3.76, "v12": -7.21,
    "v13": 1.33, "v14": -8.67, "v15": 0.27, "v16": -6.43,
    "v17": -7.89, "v18": -2.56, "v19": 1.89, "v20": 0.65,
    "v21": 0.87, "v22": -0.45, "v23": -0.12, "v24": -0.67,
    "v25": 0.34, "v26": -0.56, "v27": -0.78, "v28": -0.23
  }'
```

---

## Local Development (without Docker)

**Terminal 1 — Python ML Service:**

```bash
cd python-ml
conda activate microservice-tf   # Python 3.10 + tensorflow
uvicorn app:app --port 8001
```

**Terminal 2 — Java API:**

```bash
cd java-api
./mvnw spring-boot:run
```

**Terminal 3 — Frontend:**

Open `frontend/index.html` in your browser.
