# SpamGuard

SMS Scam Detection Application: scikit-learn ML Model + FastAPI API + Android MVVM App (Sup'Ptic, License 3).

## 1. Train the ML Model
```bash
python -m venv .venv && source .venv/bin/activate   # Windows: .venv\Scripts\activate
pip install -r requirements.txt
python ml/train.py
```

## 2. Launch the Local API (Optional)
```bash
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Swagger documentation: http://localhost:8000/docs
```

## 3. Hosted Production API
- **Live Endpoint:** `https://spamguard.sikapal.org/`
- **Health Check:** `https://spamguard.sikapal.org/api/sante`
- **Swagger Documentation:** `https://spamguard.sikapal.org/docs`

## 4. Run the Android App
Open the project in Android Studio, select your emulator or physical Android phone, and click **Run**.

## Test Set Results
| Model | Accuracy | Spam Precision | Spam Recall | F1 Score |
|---|---|---|---|---|
| Naive Bayes | 98.7 % | 99.3 % | 91.3 % | 95.1 % |
| Logistic Regression | 98.3 % | 93.9 % | 93.3 % | 93.6 % |

## Features & Extras
- **Live Server Status Chip:** Displays real-time server status (*Server Online*, *Server Offline*, *Checking…*) in the UI header.
- **Response Time Measurement:** Displays response duration for each analysis (e.g. `Response in 184 ms`).
- **Server API Switcher:** Allows toggling between Hosted Production Server and Local PC Server from the app options menu.
- **Detailed Error Handling:** Catches exact network exceptions and HTTP status codes (`onFailure` and `onResponse` errors).

## Data Source
Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine Learning Repository.  
https://doi.org/10.24432/C5CC84 - CC BY 4.0 License.

## Authors
- Student A (Sup'Ptic - L3)
- Student B (Sup'Ptic - L3)
