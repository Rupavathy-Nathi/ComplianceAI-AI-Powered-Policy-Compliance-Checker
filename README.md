🌟 ComplianceAI – Enterprise Policy Compliance RAG System (Spring Boot + ONNX + Qdrant + Ollama + React)

A fully offline, enterprise-grade AI Compliance Engine that analyzes user scenarios against uploaded company policies using a complete local RAG pipeline.

This system uses:

Local embeddings (ONNX – all-MiniLM-L6-v2)

Local vector database (Qdrant)

Local LLaMA model (via Ollama)

Spring Boot backend (Java 17)

React frontend

JWT authentication (Admin + User roles)

No external API keys.
No cloud dependencies.
Everything runs fully offline.

🚀 Features
🔹 Admin Capabilities

Upload policy PDF documents

Automatic PDF → text extraction

Intelligent text chunking

Local embedding generation (ONNX)

Embeddings stored in Qdrant

Policies become searchable by semantic similarity

🔹 User Features

Enter real-world scenarios

System retrieves relevant policy text using RAG

Local LLaMA model generates:

Compliance decision

Risk score (0-100)

Detailed explanation

Cited policy sections

Full compliance history stored

🔹 Security

JWT-based login

Two roles:

ADMIN → upload policies

USER → compliance checks

Backend is stateless and secure

🔹 Frontend

Login page

Admin: Upload Policy UI

User/Admin: Compliance Checker UI

Clean, minimal, and functional

🧠 RAG Architecture Overview
Full end-to-end pipeline:

PDF Upload → Backend

Extract text using PDFBox

Chunk text into manageable blocks

Generate embeddings using ONNX Runtime

Store embeddings in Qdrant as vectors

User enters scenario

Embed scenario locally

Qdrant vector search retrieves top-K policy chunks

Prompt built with scenario + relevant chunks

Local LLaMA model generates:

COMPLIANT / NOT_COMPLIANT / BORDERLINE

riskScore

explanation

referenced policy sections

Structured JSON response

History saved in DB

Frontend displays results

🔧 Tech Stack
Backend (Spring Boot)

Java 17

Spring Boot 3

Spring Web

Spring JPA / Hibernate

Spring Security (JWT)

ONNX Runtime

Apache PDFBox

Qdrant Java Client

Ollama LLM integration (HTTP)

Swagger/OpenAPI

AI Components

Embedding Model: all-MiniLM-L6-v2 ONNX (384-dim)

LLM: LLaMA 3.2 via Ollama

Vector Database: Qdrant

Frontend (React)

React + Hooks

Axios

JWT storage

Simple UI components

🏗 System Architecture Diagram
                      ┌────────────────────────────┐
                      │          React UI           │
                      │  - Login                   │
                      │  - Upload Policy (Admin)   │
                      │  - Compliance Checker      │
                      └───────────────┬────────────┘
                                      │  JWT Auth
                                      ▼
                      ┌────────────────────────────┐
                      │     Spring Boot Backend     │
                      │────────────────────────────│
                      │ Controllers                 │
                      │  • AuthController           │
                      │  • PolicyController         │
                      │  • ComplianceController     │
                      │────────────────────────────│
                      │ Services                    │
                      │  • PdfProcessingService     │
                      │  • EmbeddingService (ONNX)  │
                      │  • VectorStoreService       │
                      │  • ComplianceEngineService  │
                      │  • LlmService (Ollama)      │
                      │────────────────────────────│
                      │ Persistence                 │
                      │  • Users (roles)            │
                      │  • Policies metadata        │
                      │  • Compliance history       │
                      └───────────────┬────────────┘
                                      │
        ┌─────────────────────────────┼──────────────────────────────┐
        ▼                             ▼                              ▼
┌──────────────────┐       ┌────────────────────┐       ┌─────────────────────┐
│  ONNX Embedding   │       │     Qdrant DB       │       │     Ollama LLM      │
│ miniLM-L6-v2 (384)│       │ Vector similarity   │       │ LLaMA 3.2 reasoning │
│ local embeddings  │       │ chunk retrieval     │       │ structured output   │
└──────────────────┘       └────────────────────┘       └─────────────────────┘

🔐 Authentication & Roles
Admin

Upload policies

Perform compliance checks

User

Perform compliance checks only

📘 API Endpoints

Swagger UI:
👉 http://localhost:8080/swagger-ui/index.html

Auth
POST /auth/login

Policies
POST /api/policies/upload    (ADMIN only)

Compliance
POST /api/compliance/check   (ADMIN + USER)

🛢 Database Tables
1. users

id

username

password (bcrypt)

role (ADMIN/USER)

2. policy_documents

id

name

filePath

description

category

uploadedBy

3. compliance_records

id

username

scenario

decision

riskScore

explanation

createdAt

💻 How to Run the Project
Backend
Install & start Qdrant
docker run -p 6333:6333 qdrant/qdrant

Install & start Ollama
ollama pull llama3.2
ollama serve

Start Spring Boot
mvn spring-boot:run

Frontend
cd compliance-ui
npm start

📦 Sample JSON Response
{
  "decision": "NOT_COMPLIANT",
  "riskScore": 82,
  "explanation": "Sharing customer data via personal email violates Security Policy 4.2.",
  "policyChunksUsed": [
    "Employees must never transmit confidential data over personal emails...",
    "Section 4.2 – Data Handling Policy..."
  ]
}