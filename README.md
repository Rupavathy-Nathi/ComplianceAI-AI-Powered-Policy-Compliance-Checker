🌟 ComplianceAI — AI-Powered Policy Compliance Checker

ComplianceAI is an end-to-end RAG-based Compliance Checking System built with:

Spring Boot (Backend API)

React (Frontend UI)

ONNX MiniLM Embeddings

Qdrant Vector Database

Ollama Local LLM (LLaMA / Phi-3 models)

It allows users to upload policies, automatically chunk & embed them, store embeddings in Qdrant, and run intelligent compliance checks using a local LLM.

✨ Features

📄 Upload company policies

🔍 Automatic text extraction + chunking

🔢 Generate embeddings using ONNX MiniLM

📦 Store vectors in Qdrant

🤖 Retrieve relevant policy sections

💬 Get LLM-generated compliance answers (local Ollama model)

🖥 Clean React UI for upload & query

🚀 Fully offline, secure, RAG pipeline

🏗 Tech Stack
Backend

Java 17

Spring Boot

ONNX Runtime

Qdrant Client

Ollama REST API

Frontend

React

Axios

Bootstrap

🧠 How It Works (RAG Flow)

Upload Policy → PDF text extraction

Chunking → Split into meaningful sections

Embedding → ONNX model generates vector embeddings

Vector Storage → Save in Qdrant collection

Question → User query embedding

Vector Search → Retrieve top relevant chunks

LLM Prompting → Send context + query to Ollama

Final Answer → AI-generated compliance output

🔧 Setup Instructions
1. Clone the repo
git clone https://github.com/Rupavathy-Nathi/Complianceai.git

2. Download ONNX model

Model is not included due to size limits.

Download here:
🔗 https://huggingface.co/onnx-models/all-MiniLM-L6-v2-onnx/blob/main/model.onnx

Place it into:

src/main/resources/models/model.onnx

3. Start Backend
./mvnw spring-boot:run

4. Start Frontend
cd compliance-ui
npm install
npm start

🤖 LLM Setup (Ollama)

Install Ollama:

https://ollama.com/download


Pull a model (choose one):

ollama pull llama3.2
ollama pull phi3

📬 API Endpoint
POST /api/compliance/check
{
  "query": "What is the harassment policy?"
}

📝 License

This project is developed for learning, research, and portfolio purposes.
