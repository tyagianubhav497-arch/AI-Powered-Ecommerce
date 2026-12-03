# 🛒 AI-Powered E-Commerce Management System

## 📘 Overview

A full-stack e-commerce application built using Spring Boot and React.js, integrated with Generative AI for product description generation, image generation, and intelligent customer assistance.

The application uses Spring AI, Google Gemini, and PgVector to provide a RAG-based chatbot capable of retrieving product and order information through natural language queries.

---

## 🔧 Features

### Product Management

- Create, update, delete, and retrieve products.
- Keyword-based search and category filtering.
- Product image upload and retrieval.
- Product availability and inventory management.

### Order Management

- Shopping cart and quantity management.
- Order placement and price calculation.
- Automatic stock updates after order placement.
- Customer and order information management.

###  AI Features

- AI-powered product description generation.
- AI-powered product image generation using Google Gemini.
- Retrieval-Augmented Generation (RAG) based chatbot.
- Semantic product search and recommendations.
- Conversational order information retrieval.
- Vector embeddings for product and order documents.
- Vector store synchronization with inventory updates.

---

##  Technologies Used

| Component | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 4.1.0 |
| Frontend | React.js, Vite |
| AI Framework | Spring AI |
| AI Provider | Google Gemini |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Vector Store | PgVector |
| Containerization | Docker, Docker Compose |
| Build Tool | Maven |
| API Testing | Postman |
| Database Management | pgAdmin |

---

##  RAG and Vector Embeddings

The chatbot uses semantic similarity search to retrieve relevant product and order documents from PgVector. Retrieved information is passed to Google Gemini through a prompt template to generate contextual responses.

| Component | Configuration |
|---|---|
| Embedding Model | gemini-embedding-001 |
| Vector Dimensions | 768 |
| Vector Database | PgVector |
| Retrieval Method | Similarity Search |

### Example Chatbot Queries

- Show me gaming laptops under 60,000 rupees.
- How many iPhone 16 units are available?
- Recommend a laptop within my budget.
- Show me the details of order ID XYZ.
- What is the status of my order?

---

##  API Specification

| Endpoint | Method | Description |
|---|---|---|
| `/api/products` | GET | Retrieve all products |
| `/api/product/{id}` | GET | Retrieve product by ID |
| `/api/product/{productId}/image` | GET | Retrieve product image |
| `/api/product` | POST | Add a product |
| `/api/product/{id}` | PUT | Update a product |
| `/api/product/{id}` | DELETE | Delete a product |
| `/api/product/search?keyword=xyz` | GET | Search products |

Additional APIs support order placement, AI description generation, AI image generation, and chatbot interactions.

---

##  Installation

### Prerequisites

- Java 21
- Maven
- Node.js and npm
- Docker Desktop
- Google Gemini API Key

### Backend Setup

1. Clone the repository.
2. Open the `springEcom` folder in IntelliJ IDEA.
3. Create a `.env` file inside the backend folder.

```env
GEMINI_API_KEY=your_api_key
GEMINI_EMBEDDING_API_KEY=your_embedding_api_key
```

4. Start Docker Desktop and run:

```bash
docker compose up -d
```

5. Run `SpringEcomApplication.java`.

Backend URL: http://localhost:8080

### Frontend Setup

Open the `frontend last` folder and run:

```bash
npm install
npm run dev
```

Frontend URL: http://localhost:5173

---

##  Project Structure

```text
AI-Powered-Ecommerce/
├── frontend last/
│   ├── src/
│   ├── public/
│   └── package.json
├── springEcom/
│   ├── src/
│   ├── docker-compose.yml
│   └── pom.xml
├── .gitignore
└── README.md
```

---

### NOTE:

API credentials are stored locally in a `.env` file and excluded from version control using `.gitignore`. The application is intended for demonstration purposes; use sample customer data when testing the chatbot.
