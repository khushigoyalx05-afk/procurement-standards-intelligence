# Procurement Standards Intelligence Platform

An AI-powered platform that helps identify potentially applicable Indian Standards (IS) from procurement specifications using document analysis, hybrid search, and evidence-based applicability assessment.

## Overview

Selecting the correct Indian Standards for procurement specifications can be challenging because of overlapping scopes, technical requirements, related standards, and revisions.

The Procurement Standards Intelligence Platform aims to simplify this process by analysing procurement requirements and identifying potentially relevant standards with supporting evidence.

The system combines AI-powered analysis, vector search, keyword retrieval, and structured standards information to assist procurement professionals in evaluating standards applicability.

**Important:** The platform provides decision-support recommendations. It does not establish legal compliance or replace official BIS verification.

## Key Features

- **Document Analysis:** Extract and analyse information from uploaded procurement documents and PDF files.
- **Standards Discovery:** Identify potentially relevant Indian Standards based on procurement requirements.
- **Hybrid Search:** Combine keyword-based retrieval and semantic vector search.
- **Applicability Assessment:** Evaluate individual procurement requirements against retrieved standards.
- **Evidence-Based Recommendations:** Display supporting evidence and distinguish recommendations from insufficiently supported matches.
- **Coverage Analysis:** Identify requirements that are covered and requirements that need further evidence.
- **Standards Relationships:** Represent relationships between related standards using graph-based data.
- **Version Information:** Support standards version and certification-related information.
- **Interactive Frontend:** Provide a user interface for submitting specifications and reviewing assessment results.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, JavaScript, CSS |
| Backend | Java, Spring Boot |
| AI Integration | Spring AI |
| Language Model | Ollama |
| Vector Database | Qdrant |
| Relational Database | MySQL |
| Graph Database | Neo4j |
| PDF Processing | Apache PDFBox |
| ORM | Spring Data JPA |
| Build Tool | Maven |

## System Architecture

```text
          USER
            |
            v
      REACT FRONTEND
            |
            v
      SPRING BOOT API
            |
            v
     DOCUMENT PROCESSING
            |
            v
   REQUIREMENT EXTRACTION
            |
            v
       HYBRID RETRIEVAL
        /           \
       v             v
  KEYWORD SEARCH  VECTOR SEARCH
       |             |
       v             v
     MYSQL         QDRANT
       \             /
        \           /
         v         v
      AI APPLICABILITY
         ASSESSMENT
              |
              v
       EVIDENCE ANALYSIS
              |
              v
      COVERAGE & GAP ANALYSIS
              |
              v
       RESULTS TO FRONTEND

       NEO4J
  Standards Relationships
```

## Repository Structure

```text
procurement-standards-intelligence/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── .mvn/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── index.html
│   ├── package.json
│   └── package-lock.json
│
├── .gitignore
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java 25
- Maven (or use the included Maven Wrapper)
- Node.js and npm
- MySQL
- Qdrant
- Neo4j
- Ollama

You also need the language model configured in your Ollama installation.

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/khushigoyalx05-afk/procurement-standards-intelligence.git

cd procurement-standards-intelligence
```

### 2. Configure Backend

Navigate to the backend:

```bash
cd backend
```

Configure the required database connections, AI model settings, and service endpoints in your local Spring Boot configuration.

Do not commit credentials or private configuration files.

Run the backend:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

### 3. Configure Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend development URL depends on your Vite configuration.

## Applicability Assessment

The platform is designed to distinguish between:

- **Recommended:** Evidence supports a potentially applicable standard.
- **Potential:** A standard may be relevant, but further verification is needed.
- **Needs Evidence:** Available information is insufficient to establish applicability.

Recommendations should be reviewed against official standards and applicable procurement requirements.

## Responsible Use and Data Rights

This project is intended for research, development, and procurement decision support.

Users must ensure they have appropriate rights to upload, process, store, and distribute any standards documents or procurement materials.

Indian Standards and other third-party materials may be subject to copyright and licensing restrictions. This repository does not grant permission to reproduce or redistribute protected materials.

## Current Status

The project has a working full-stack implementation with AI integration, hybrid retrieval, standards assessment, and evidence-oriented analysis.

Further validation with real procurement organisations and authorised standards datasets is necessary before commercial or production deployment.

## Author

**Khushi Goyal**

GitHub: [@khushigoyalx05-afk](https://github.com/khushigoyalx05-afk)

## License

License and third-party data permissions should be reviewed before redistribution or commercial use.
