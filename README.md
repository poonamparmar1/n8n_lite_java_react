# Mini Workflow Automation System

A visual workflow builder inspired by n8n/Zapier with RAG capabilities and conversation memory.

## Features

- **Visual Workflow Builder** - Drag & drop nodes to create workflows
- **5 Node Types**:
  - Input Node - Accepts text/file input
  - Store Node - Chunks and stores text in knowledge base
  - RAG Node - Retrieves relevant info and generates answers
  - Memory Node - Maintains conversation context
  - Output Node - Displays results
- **Execution Engine** - Runs workflows sequentially with progress tracking
- **Knowledge Base** - MySQL-backed storage with keyword search
- **Conversation Memory** - Stores chat history for context

## Tech Stack

**Backend:**
- Java 17 + Spring Boot 3.2
- Spring Data JPA
- MySQL

**Frontend:**
- React 18
- Vite
- Axios

## Setup

### Prerequisites
- Java 17+
- Maven
- Node.js 18+
- MySQL

### Database Setup
```sql
CREATE DATABASE workflow_db;
```

Update `backend/src/main/resources/application.properties` with your MySQL credentials.

### Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs on http://localhost:8080

### Frontend
```bash
cd frontend
npm install
npm run dev
```

Frontend runs on http://localhost:3000

## Usage

### 1. Create Workflows
- Click "New Workflow"
- Add nodes from sidebar
- Save workflow

### 2. Pre-built Workflows

**Ingestion Workflow:**
Input → Store → Output
- Paste text
- Chunks and stores in knowledge base

**Query Workflow:**
Input → RAG → Memory → Output
- Ask questions
- Retrieves relevant chunks
- Generates contextual answers
- Saves conversation history

### 3. Execute
- Select workflow
- Enter input text
- Set session ID (for memory)
- Click "Run Workflow"
- View logs and output

## API Endpoints

- `GET /api/workflows` - List all workflows
- `POST /api/workflows` - Create workflow
- `PUT /api/workflows/{id}` - Update workflow
- `DELETE /api/workflows/{id}` - Delete workflow
- `POST /api/execute` - Execute workflow
- `GET /api/knowledge` - View knowledge base

## Database Schema

**workflows** - Workflow definitions
**nodes** - Node configurations
**knowledge_chunks** - Text chunks for RAG
**conversation_memory** - Chat history

## Future Enhancements

- Semantic embeddings for better retrieval
- LLM integration for answer generation
- File upload support
- Workflow templates
- Advanced node configuration
- Real-time execution monitoring
