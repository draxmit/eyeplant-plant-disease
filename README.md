# EyePlant — Plant-Disease Detection (ResNet-9 + Flask API + Android)

> A phone-first plant-disease classifier: photograph a leaf, get an instant diagnosis. Built to help
> catch crop pests and diseases (*organisme pengganggu tanaman*) early, when they're still treatable.
> A 3-person project — **my part was the machine-learning model and the inference API**.

**Context:** Applied ML project (BINUS AI coursework, extended into a student proposal)
**My role:** 🧠 **ResNet-9 model + Flask REST inference API** (end to end)
**Result:** **98.8%** validation accuracy across **38 disease classes**

---

## Problem

Plant diseases and pests cause large, avoidable crop losses, and smallholder farmers rarely have quick
access to an agronomist. The goal: let anyone photograph a leaf on a phone and receive an on-device-fast
disease prediction, so treatment can start early.

## What I built

I owned the **model** and the **serving API** — the parts that turn a leaf photo into a prediction:

- A **ResNet-9** convolutional network (~6.6M parameters) built in PyTorch with residual blocks,
  BatchNorm, and max-pooling.
- Trained on the **PlantVillage** dataset (~87K leaf images, 38 classes across 14 species) with
  **One-Cycle LR** scheduling, gradient clipping (0.1), weight decay (1e-4), and Adam — reaching
  **98.8% validation accuracy**.
- A **Flask REST API** (`POST /buatmodel`) that accepts an uploaded image and returns the predicted
  disease class as JSON, ready for the mobile client to call.

## System architecture

```mermaid
flowchart LR
    A[Android app<br/>photo of a leaf] -->|HTTP POST image| B[Flask API<br/>POST /buatmodel]
    B --> C[Preprocess · PIL]
    C --> D[ResNet-9 · PyTorch<br/>38-class classifier]
    D -->|predicted class| E[JSON response]
    E -->|disease name| A
```

## Result

- **98.8%** validation accuracy (38 classes) after One-Cycle training.
- End-to-end working system — model → REST API → Android client — which is the part I'm proudest of.

## Honest limitations & next steps

PlantVillage images are clean, lab-style photos. The most important next step is **real field data**
(cluttered backgrounds, mixed lighting, partial leaves) to make the model robust for actual on-farm use.

---

## Tech stack

**My parts:** `Python` · `PyTorch` (ResNet-9) · `Flask` · `PIL`
**Wider project:** `Kotlin` / Android client · Figma UI

## Repository structure

```
eyeplant-plant-disease/
├── api/
│   ├── app.py                 # Flask inference endpoint (POST /buatmodel)
│   └── requirements.txt
├── model/
│   └── train_resnet9.ipynb    # ResNet-9 architecture + training (One-Cycle LR)
├── android/                   # Kotlin Android client (built by Nathanael Moses) + a "PlantyAI" Gemini chat
│   └── app/src/main/…
├── README.md
└── .gitignore
```

## How to run the API

> ⚠️ The trained weights (`model.pt`) are **not committed** (large binary). Train via the notebook to
> produce `model.pt`, then place it next to `app.py`.

```bash
cd api
pip install -r requirements.txt
flask run                      # serves POST /buatmodel
```

## Android app

The Kotlin client lives in [`android/`](./android) (built by **Nathanael Moses**). It calls the Flask API
for leaf diagnosis and adds a Gemini-powered **"PlantyAI"** chat. To build it, copy
`android/local.properties.example` → `android/local.properties` and set your own `GEMINI_API_KEY` —
no keys are committed.

## Screenshots

<!-- TODO: add screenshots -->
- `TODO:` app screenshot (leaf photo → diagnosis)
- `TODO:` training/accuracy curve from the notebook
- `TODO:` example API request/response

---

## Team & credits

A 3-person project. My contribution was the **ML model and the Flask inference API** (end to end).

- **Nathanael Moses** — Android / Kotlin mobile app
- **Adhika Gunawan** — UI/UX design (Figma)

The written student proposal was a collaborative effort by the whole team.
