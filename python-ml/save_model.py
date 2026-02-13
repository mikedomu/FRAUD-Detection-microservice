import pandas as pd
import joblib
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
from imblearn.over_sampling import SMOTE
from xgboost import XGBClassifier

# 1. Załaduj dane (zmień ścieżkę do swojego creditcard.csv)
df = pd.read_csv('./data/creditcard.csv')

# 2. Skalowanie (tak jak w data_preparation)
scaler = StandardScaler()
df['scaled_amount'] = scaler.fit_transform(df['Amount'].values.reshape(-1, 1))
df['scaled_time'] = scaler.fit_transform(df['Time'].values.reshape(-1, 1))
df.drop(['Amount', 'Time'], axis=1, inplace=True)

# 3. Split
X = df.drop('Class', axis=1)
Y = df['Class']
X_train, X_test, y_train, y_test = train_test_split(X, Y, test_size=0.2, random_state=42, stratify=Y)

# 4. SMOTE
smote = SMOTE(random_state=42)
X_train_smote, y_train_smote = smote.fit_resample(X_train, y_train)

# 5. Trenuj XGBoost
xgb_model = XGBClassifier(n_estimators=100, random_state=42, use_label_encoder=False, eval_metric='logloss')
xgb_model.fit(X_train_smote, y_train_smote)

# 6. Zapisz model i scaler
joblib.dump(xgb_model, 'model.pkl')
joblib.dump(scaler, 'scaler.pkl')

# 7. Zapisz nazwy kolumn (potrzebne w FastAPI)
joblib.dump(list(X_train.columns), 'columns.pkl')

print("Saved: model.pkl, scaler.pkl, columns.pkl")