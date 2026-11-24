# 🏋️ FitPulse AI – AI-Powered Fitness Tracker & Intelligence Platform

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0-blue.svg)](https://spring.io/projects/spring-ai)
[![Google Gemini](https://img.shields.io/badge/AI-Google%20Gemini%201.5%20Flash-4285F4.svg)](https://ai.google.dev/)
[![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-blue.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Frontend-Thymeleaf%20%2B%20Bootstrap%205-green.svg)](https://www.thymeleaf.org/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)

**FitPulse AI** is a production-grade, full-stack fitness tracking and personalized intelligence platform built using **Java 17**, **Spring Boot 3.4.5**, **Spring AI**, **Google Gemini API**, **MySQL**, and **Thymeleaf**.

It provides personalized AI workout recommendations, an authenticated conversational fitness assistant chatbot, intelligent activity trend analysis, weekly 7-day workout plan generation, nutrition guidance, and a modern, responsive web dashboard.

---

## 📑 Table of Contents
- [Architecture & Tech Stack](#-architecture--tech-stack)
- [Key Features](#-key-features)
  - [1. AI-Powered Fitness Intelligence](#1-ai-powered-fitness-intelligence)
  - [2. Full-Stack Thymeleaf Frontend](#2-full-stack-thymeleaf-frontend)
  - [3. Security & Zero-Trust Data Isolation](#3-security--zero-trust-data-isolation)
- [Database Architecture](#-database-architecture)
- [REST API Reference](#-rest-api-reference)
- [Configuration & Environment Variables](#-configuration--environment-variables)
- [Local Setup & Running](#-local-setup--running)
- [Docker & Render Deployment](#-docker--render-deployment)
- [Testing](#-testing)
- [Medical Disclaimer](#-medical-disclaimer)

---

## 🏛️ Architecture & Tech Stack

```
fitpulse-ai/
├── Controller Layer       # REST & Web MVC Controllers (AiFitnessController, WorkoutController, ActivityController, WebDashboardController, WebAuthController)
├── Service Layer          # Business logic & AI orchestration (AiFitnessService, GeminiAiService, WorkoutService, ActivityService, UserService)
├── Security Layer         # Spring Security 6, JWT dual-token filter (Cookie + Bearer Header), CustomUserDetailsService
├── DTO Layer              # Strongly typed & validated requests/responses (Jakarta Validation)
├── Persistence Layer      # Spring Data JPA Repositories (User, Activity, Recommendation, FitnessChatHistory, WorkoutPlan)
├── Database               # MySQL 8.0 relational schema with JSON attributes & foreign key cascades
└── Frontend               # Thymeleaf 3, HTML5, CSS3, JavaScript (ES6+), Bootstrap 5, Bootstrap Icons, Chart.js
```

### Technology Matrix
| Component | Technology | Version | Purpose |
|---|---|---|---|
| **Language** | Java | 17 (LTS) | Core backend language |
| **Framework** | Spring Boot | 3.4.5 | Production web framework & DI container |
| **AI Integration** | Spring AI (`spring-ai-starter-model-openai`) | 1.0.0 | Orchestrates communication with Gemini via OpenAI-compatible endpoints |
| **AI Model** | Google Gemini 1.5 Flash | Free Tier | High-performance multimodal LLM for fitness coaching |
| **Security** | Spring Security & JJWT | 0.13.0 | Stateless JWT authentication with dual Header/Cookie extraction |
| **Database** | MySQL | 8.0 | Primary relational datastore with auto-DDL updating |
| **ORM** | Spring Data JPA / Hibernate | 6.6.13 | Object-relational mapping, custom queries, JSON type mapping |
| **Frontend** | Thymeleaf, Bootstrap 5, Chart.js | 5.3.3 | Responsive dark-slate UI, mobile-first layouts, data visualization |
| **API Docs** | SpringDoc OpenAPI | 2.8.6 | Interactive Swagger UI documentation |
| **Build & Deploy**| Maven Wrapper & Docker | 3.9.9 / Temurin 17 | Multi-stage containerization & Render cloud deployment |

---

## 🌟 Key Features

### 1. AI-Powered Fitness Intelligence

#### A. 🏋️ Personalized Workout Recommendations
- Evaluates user fitness goals (`WEIGHT_LOSS`, `MUSCLE_BUILDING`, `ENDURANCE`, `GENERAL_FITNESS`, `FLEXIBILITY`).
- Ingests recent activity logs, workout frequency, and intensity history to prevent overtraining.
- Generates structured recommendations categorized into **Target Workouts**, **Actionable Improvements**, **Technique Suggestions**, and **Safety Precautions**.
- Results are saved to the database and viewable on the user's dashboard.

#### B. 💬 FitPulse AI Assistant Chatbot
- Authenticated, real-time interactive fitness coach powered by Google Gemini.
- Full conversational memory scoped strictly to the authenticated user.
- Responds to training queries, injury prevention, active recovery, progressive overload, and hydration.
- User-friendly web UI featuring typing indicators, message bubbles, and pre-built prompt suggestion chips.
- Clear history action with instant conversation wipe.

#### C. 📈 AI Activity & Trend Analysis
- Ingests logged activities (Running, Cycling, Weight Training, HIIT, Yoga, Swimming, etc.).
- Computes aggregate metrics: total sessions, cumulative duration (minutes), and total calories burned.
- Produces an automated qualitative review: **Consistency Analysis**, **Volume Assessment**, **Progress Trends**, and **Actionable Recommendations**.

#### D. 📅 Weekly Workout Plan Generator
- Generates tailored 7-day progressive workout plans specifying day-by-day split, exercises, target sets, reps, duration, and scheduled active rest days.
- Automatically saves plans under the user's profile with lifecycle management (view, regenerate, delete).

#### E. 🥗 AI Nutrition Suggestions
- Provides evidence-based nutrition tips tailored to caloric demands and athletic goals.
- Includes strict disclaimers clarifying that advice is for general wellness only and does not substitute medical diagnosis.

---

### 2. Full-Stack Thymeleaf Frontend

The application features 8 modern, dark-slate styled, mobile-responsive pages:

1. **Login Page (`/login`):** Sleek authentication portal with validation error alerts and automatic JWT cookie assignment.
2. **Registration Page (`/register`):** User onboarding form with password confirmation.
3. **Fitness Dashboard (`/dashboard`):** Real-time metric cards (total workouts, active hours, calories burned), recent workouts list, quick modal workout logger, and AI recommendation shortcuts.
4. **Activity History (`/activities`):** Filterable workout table with activity badges, duration, calories, formatted timestamps, and one-click deletion.
5. **AI Fitness Assistant (`/ai/chat`):** WhatsApp/ChatGPT-style bubble interface with live loading indicators, prompt chips, and conversation wipe.
6. **AI Recommendations (`/ai/recommendations`):** Goal and frequency selector with structured response cards.
7. **Weekly Workout Plan (`/ai/workout-plan`):** Comprehensive 7-day schedule breakdown, exercise sets/reps, and plan generator.
8. **Fitness Analytics (`/analytics`):** Interactive Chart.js activity distribution doughnut chart, summary metrics, and on-demand AI analysis.

---

### 3. Security & Zero-Trust Data Isolation

- **Zero-Trust User Identity:** All user operations resolve the caller's ID exclusively from `SecurityContextHolder.getContext().getAuthentication().getPrincipal()`. Client-supplied user IDs in request bodies are ignored.
- **Cross-User Data Protection:** Users cannot view, modify, or delete another user's workout plans, activities, or chat histories.
- **Dual Authentication Support:**
  - **REST API / Swagger:** Accepts standard `Authorization: Bearer <token>` headers.
  - **Web Browser / Thymeleaf:** Automatically extracts and validates `jwt_token` stored in an HttpOnly cookie.
- **Credential Protection:** API keys and database credentials are fully externalized to environment variables and never exposed to client-side scripts.

---

## 🗄️ Database Architecture

The application connects to MySQL (schema: `fitnessdb`). Tables are managed automatically via Hibernate `ddl-auto=update`:

```mermaid
erDiagram
    USERS ||--o{ ACTIVITY : logs
    USERS ||--o{ RECOMMENDATION : receives
    USERS ||--o{ FITNESS_CHAT_HISTORY : chats
    USERS ||--o{ WORKOUT_PLANS : owns
    ACTIVITY ||--o{ RECOMMENDATION : references

    USERS {
        varchar id PK
        varchar email UK
        varchar password
        varchar first_name
        varchar last_name
        enum role
        datetime created_at
        datetime updated_at
    }

    ACTIVITY {
        varchar id PK
        varchar user_id FK
        enum type
        int duration
        int calories_burned
        datetime start_time
        json additional_metics
        datetime created_at
        datetime updated_at
    }

    RECOMMENDATION {
        varchar id PK
        varchar user_id FK
        varchar activity_id FK
        text recommendation
        json improvements
        json suggestions
        json safety
        datetime created_at
        datetime updated_at
    }

    FITNESS_CHAT_HISTORY {
        varchar id PK
        varchar user_id FK
        text user_message
        text ai_response
        datetime created_at
    }

    WORKOUT_PLANS {
        varchar id PK
        varchar user_id FK
        varchar plan_name
        varchar fitness_goal
        varchar fitness_level
        int duration_weeks
        text plan_details
        text nutrition_notes
        text disclaimer
        datetime created_at
        datetime updated_at
    }
```

---

## 📡 REST API Reference

All `/api/**` endpoints (except `/api/auth/**` and `/v3/api-docs/**`) require JWT authentication.

### Authentication Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user account |
| `POST` | `/api/auth/login` | Authenticate and obtain JWT token |

### Activity Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/activities` | Log a new workout activity for the current user |
| `GET` | `/api/activities` | Retrieve all activities belonging to the current user |
| `GET` | `/api/activities/{id}` | Get specific activity details (ownership verified) |
| `DELETE` | `/api/activities/{id}` | Delete an activity (ownership verified) |

### AI Intelligence Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/ai/recommendations` | Generate personalized workout recommendations |
| `POST` | `/api/ai/chat` | Send a prompt to the AI Fitness Assistant |
| `GET` | `/api/ai/chat/history` | Retrieve user chat history |
| `DELETE` | `/api/ai/chat/history` | Clear user chat history |
| `GET` | `/api/ai/analysis` | Run comprehensive AI activity analysis |
| `POST` | `/api/ai/workout-plan` | Generate and save a 7-day weekly workout plan |
| `GET` | `/api/ai/workout-plan` | Retrieve all workout plans for the user |
| `POST` | `/api/ai/nutrition` | Get personalized nutrition recommendations |

### Workout Plan Endpoints
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/workouts/plans` | Generate and persist a workout plan |
| `GET` | `/api/workouts/plans` | Retrieve all plans owned by the user |
| `GET` | `/api/workouts/plans/{planId}`| Retrieve a specific workout plan |
| `DELETE` | `/api/workouts/plans/{planId}`| Delete a workout plan |

### Interactive Swagger UI
Explore and test all REST endpoints interactively via Swagger UI:
- **URL:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## ⚙️ Configuration & Environment Variables

The application is configured through `application.properties` and supports dynamic environment variable overrides:

| Variable | Description | Default Local Value |
|---|---|---|
| `PORT` | HTTP port (Render dynamic port support) | `8080` |
| `DB_URL` | MySQL JDBC connection string | `jdbc:mysql://localhost:3306/fitnessdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | `shubham461` |
| `GEMINI_API_KEY` | Google Gemini API Key | *(empty - set via env)* |
| `GEMINI_BASE_URL` | Gemini OpenAI-compatible base URL | `https://generativelanguage.googleapis.com/v1beta/openai` |
| `GEMINI_MODEL` | Gemini model name | `gemini-1.5-flash` |
| `JWT_SECRET` | 256-bit Base64 secret key for token signing | Built-in default (override in production) |
| `JWT_EXPIRATION_MS` | JWT token validity in milliseconds | `172800000` (48 hours) |

> [!TIP]
> To get a free Google Gemini API key, visit [Google AI Studio](https://aistudio.google.com/) and generate a key for the Gemini 1.5 Flash model.

---

## 💻 Local Setup & Running

### Prerequisites
- **JDK 17 or higher** installed (`java -version`)
- **MySQL 8.0** running on port `3306`
- **Maven 3.8+** (or use the included `./mvnw` wrapper)

### Step 1: Clone or Extract the Project
```bash
cd fitness-tracker-main/fitness
```

### Step 2: Set Your Gemini API Key
**On Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY="your-gemini-api-key"
```

**On Linux/macOS:**
```bash
export GEMINI_API_KEY="your-gemini-api-key"
```

### Step 3: Run the Application
Using the Maven wrapper:
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Or build and execute the packaged JAR:
```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/fitness-0.0.1-SNAPSHOT.jar
```

### Step 4: Open in Your Browser
- Web UI: **[http://localhost:8080/login](http://localhost:8080/login)**
- Swagger Docs: **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

---

## 🐳 Docker & Render Deployment

### 1. Build the Docker Image Locally
```bash
docker build -t fitpulse-ai -f Dockerfile .
```

### 2. Run Locally with Docker
```bash
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/fitnessdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
  -e DB_USERNAME="root" \
  -e DB_PASSWORD="your-mysql-password" \
  -e GEMINI_API_KEY="your-gemini-api-key" \
  fitpulse-ai
```

### 3. Deploying to Render

1. **Create Web Service:** In the [Render Dashboard](https://dashboard.render.com/), click **New +** -> **Web Service**.
2. **Connect Repository:** Select your Git repository containing the project.
3. **Runtime:** Choose **Docker**.
4. **Dockerfile Path:** Ensure it points to `Dockerfile` (or `fitness-tracker-main/Dockerfile`).
5. **Environment Variables:** In the **Environment** tab, add:
   - `DB_URL`: Your cloud MySQL/PostgreSQL connection string (e.g. from Aiven, PlanetScale, Neon, or AWS RDS).
   - `DB_USERNAME`: Database username.
   - `DB_PASSWORD`: Database password.
   - `GEMINI_API_KEY`: Your Google Gemini API Key.
   - `JWT_SECRET`: A secure 256-bit base64-encoded secret key.
6. **Automatic Port Binding:** Render injects the `$PORT` environment variable. The Docker entrypoint automatically configures `-Dserver.port=${PORT:-8080}`.
7. Click **Deploy Web Service**. Once live, your full-stack application and REST APIs are accessible at `https://<your-service>.onrender.com`.

---

## 🧪 Testing

The project includes an automated test suite verifying AI services, activity calculations, workout plan lifecycle, controller access, and application context:

```bash
cd fitness-tracker-main/fitness
.\mvnw.cmd test
```

### Test Suite Summary:
- `AiFitnessServiceTest`: 6 unit tests covering prompt construction, JSON parsing, conversation memory context, error handling, and medical disclaimers.
- `ActivityServiceTest`: 3 unit tests verifying calorie/duration aggregations, user ownership isolation, and deletion security.
- `WorkoutServiceTest`: 3 unit tests covering plan creation, listing, and deletion.
- `AiFitnessControllerTest`: 3 web layer tests with mocked Spring Security context.
- `FitnessApplicationTests`: Verifies Spring context loading and bean wiring.
- **Results:** 16 tests run, 0 failures, 0 errors.

---

## ⚠️ Medical Disclaimer

> [!IMPORTANT]
> FitPulse AI provides general fitness tracking, workout planning, and lifestyle wellness recommendations powered by artificial intelligence. It does **not** provide medical advice, diagnosis, or treatment. Users should always consult a licensed physician or healthcare professional before beginning any new exercise regimen or altering dietary habits.
