# Fraud Detection Microservice

A fraud detection system that uses two ML models (XGBoost and a neural network) to analyze credit card transactions in real time. Built as a microservice project to learn how Java and Python services communicate through REST APIs inside Docker containers.

The idea was to take the [Kaggle Credit Card Fraud dataset](https://www.kaggle.com/datasets/mlg-ulb/creditcardfraud) and build something that actually runs as a service — not just a notebook.

## How it works

```
Frontend (:3000)  →  Java API (:8080)  →  Python ML Service (:8001)
                     Spring Boot            FastAPI + XGBoost + Keras
```

1. You submit a transaction (JSON with amount + 28 PCA-transformed features)
2. Java API passes it to the Python service
3. Python runs the data through both models and returns fraud probabilities
4. Java decides: if either model says fraud → BLOCKED, otherwise APPROVED
5. Frontend shows both models' results side by side so you can compare them

## Running it

You need Docker Desktop and the Kaggle dataset.

```bash
git clone https://github.com/mikedomu/FRAUD-Detection-microservice.git
cd FRAUD-Detection-microservice
```

Before Docker will work, you need to generate the model files:

1. Download `creditcard.csv` from [Kaggle](https://www.kaggle.com/datasets/mlg-ulb/creditcardfraud) and put it in `python-ml/data/` (create the folder if it doesn't exist; it's gitignored because the file is ~150 MB):

   ```bash
   mkdir -p python-ml/data
   mv ~/Downloads/creditcard.csv python-ml/data/
   ```

   You should end up with `python-ml/data/creditcard.csv`.
2. Run the `python-ml/save_model.ipynb` notebook (run `cd python-ml && uv sync` first; uv installs Python 3.10 and the deps from `pyproject.toml`)
3. This creates `model.pkl`, `nn_model.keras`, `scaler.pkl`, `columns.pkl`, `thresholds.pkl` in `python-ml/`

Then:

```bash
docker-compose up --build
```

That's it. Three services start up:

- **http://localhost:3000** — the dashboard (this is what you want to open)
- **http://localhost:8080/swagger-ui.html** — Java API docs
- **http://localhost:8001/docs** — Python API docs

## What the dashboard does

There's a JSON input field where you paste transaction data. Three buttons:

- **Check Transaction** — sends whatever JSON you have
- **Test Fraud Transaction** — fills in a known fraud example
- **Random Transaction** — generates random values (most will be approved, some flagged)

On the right side you see both models' predictions — probability, threshold, and whether it passed or not. Below that there's a history table.

## The models

Both trained on the Kaggle dataset (284k transactions, only 492 are fraud). Used SMOTE to handle the class imbalance.

**XGBoost** — 100 estimators, threshold 0.6639 for ≥85% recall. Precision came out to about 80%.

**Neural Network** — simple architecture: Dense(32) → Dropout → Dense(16) → Dense(1, sigmoid). Trained with early stopping. Threshold 0.6353 for ≥85% recall. Precision around 51% — worse than XGBoost but that's kind of the point of comparing them.

The thresholds aren't the default 0.5 — they were tuned to catch at least 85% of actual frauds. This is configurable in `save_model.ipynb`.

## API

**POST** `/api/transaction` — check a transaction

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

Returns something like:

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
  "status": "APPROVED"
}
```

**GET** `/api/transactions` — history of checked transactions

**GET** `/api/stats` — how many total, approved, blocked, fraud rate

## Testing with curl

Normal transaction:

```bash
curl -X POST http://localhost:8080/api/transaction \
  -H "Content-Type: application/json" \
  -d '{"amount":149.99,"v1":-1.35,"v2":1.19,"v3":0.73,"v4":0,"v5":0,"v6":0,"v7":0,"v8":0,"v9":0,"v10":0,"v11":0,"v12":0,"v13":0,"v14":0,"v15":0,"v16":0,"v17":0,"v18":0,"v19":0,"v20":0,"v21":0,"v22":0,"v23":0,"v24":0,"v25":0,"v26":0,"v27":0,"v28":0}'
```

Fraud transaction:

```bash
curl -X POST http://localhost:8080/api/transaction \
  -H "Content-Type: application/json" \
  -d '{"amount":2125.87,"v1":-2.31,"v2":2.76,"v3":-3.55,"v4":2.46,"v5":-1.43,"v6":-1.01,"v7":-3.21,"v8":1.12,"v9":-2.45,"v10":-5.05,"v11":3.76,"v12":-7.21,"v13":1.33,"v14":-8.67,"v15":0.27,"v16":-6.43,"v17":-7.89,"v18":-2.56,"v19":1.89,"v20":0.65,"v21":0.87,"v22":-0.45,"v23":-0.12,"v24":-0.67,"v25":0.34,"v26":-0.56,"v27":-0.78,"v28":-0.23}'
```

## Project structure

```
├── frontend/
│   ├── index.html
│   └── Dockerfile
├── java-api/
│   ├── src/main/java/com/fraud/java_api/
│   │   ├── TransactionController.java
│   │   ├── TransactionRequest.java
│   │   ├── FraudDetectionService.java
│   │   └── AppConfig.java
│   ├── src/test/              # 3 JUnit tests
│   ├── Dockerfile
│   └── pom.xml
├── python-ml/
│   ├── data/
│   │   └── creditcard.csv     # download from Kaggle (not in repo)
│   ├── app.py                 # FastAPI with /predict and /health
│   ├── save_model.ipynb       # trains both models
│   ├── test_app.py            # 3 pytest tests
│   ├── pyproject.toml         # deps (managed by uv)
│   ├── uv.lock
│   └── Dockerfile
├── docker-compose.yml
└── README.md
```

## Tests

```bash
cd python-ml && uv run pytest test_app.py -v    # 3 tests
cd java-api && ./mvnw clean test          # 3 tests
```

## Running locally (without Docker)

If you want to run the services separately:

```bash
# Terminal 1 — Python
cd python-ml
uv sync
uv run uvicorn app:app --port 8001

# Terminal 2 — Java
cd java-api
./mvnw spring-boot:run

# Then open frontend/index.html in your browser
```
