@"
# 🌱 EcoSchool TN — School Eco-Challenge Portal

> **ESPRIT Final Project — Microservices & Web Development**  
> **Shared Theme:** Protecting the Environment in Tunisia

---

## 📋 1. Topic & Problem Statement

### Context in Tunisia
Tunisia faces urgent environmental challenges that require early behavioral change and data-driven coordination:
* **Water Stress:** National dam reserves dropped to 37%–57% capacity (and as low as 12%–13% in central Tunisia).
* **Waste Management:** Tunisia produces ~2.6 million tonnes of household waste annually (365 kg/person), with only 4%–7% recycled and ~85% sent to landfills.
* **Energy & Awareness:** Reducing long-term waste and resource consumption starts with environmental education and measurable habits in schools.

### Our Solution
**EcoSchool TN** is a microservices web platform connecting Tunisian schools, teachers, and environmental coordinators. Classes register on the platform, log weekly eco-friendly actions (water, waste, and energy conservation), take interactive quizzes on Tunisian ecology, consult saving guides, and earn automated badges on a regional leaderboard.

---

## 👥 2. Target Users & Roles

| Role | Users | Value Delivered |
| :--- | :--- | :--- |
| **`SCHOOL_ADMIN`** | School Directors & Staff | Registers participating classes, manages student counts, and tracks school-wide rankings. |
| **`TEACHER`** | Primary & Secondary Teachers | Logs weekly class eco-actions, runs interactive quizzes with students, and accesses grade-level saving guides. |
| **`COORDINATOR`** | NGO / Ministry Educators | Creates Tunisian ecology quizzes, publishes eco-tips, and monitors regional environmental impact analytics. |

---

## 👨‍💻 3. Team Members & Task Distribution

| Member | GitHub Username | Assigned Modules |
| :--- | :--- | :--- |
| **Member 1** | `@username1` | `school` microservice, `gateway`, Architecture Diagrams |
| **Member 2** | `@username2` | `action` microservice, `eureka`, OpenFeign integration |
| **Member 3** | `@username3` | `quiz` microservice, `configserver`, Keycloak (`auth`) |
| **Member 4** | `@username4` | `tip` microservice, `reward` (Advanced Service), Angular `frontend` |

---

## 🛠️ 4. Project Management
* **Board Tool:** GitHub Projects / Trello *(Update link once board is live)*
* **Link:** `[Insert Project Board URL Here]`
* **Workflow:** `To Do` → `In Progress` → `Review` → `Done`

---

## 🏗️ 5. Microservices Architecture

The system follows a **Database-per-Service** bounded-context pattern orchestrated via Docker Compose:

### Infrastructure & Security
* **Auth Service (`auth` — Keycloak `:8180`):** Centralized OAuth2 / OpenID Connect Identity Provider issuing JWT tokens with role-based access control.
* **API Gateway (`gateway` — `:8080`):** Spring Cloud Gateway routing all frontend requests (`lb://SERVICE-NAME`) and validating Bearer JWT tokens.
* **Service Registry (`eureka` — `:8761`):** Netflix Eureka server for dynamic service discovery and health checks.
* **Config Server (`configserver` — `:8888`):** Spring Cloud Config Server serving centralized `.yml` configurations from Git.
* **Message Broker (RabbitMQ — `:5672`):** Event bus (`ecoschool.events` topic exchange) for asynchronous communication.

### Business Microservices (6 Services Total: Auth + 5 Functional)

| Service | Port | Database | CRUD Entity & Responsibility |
| :--- | :--- | :--- | :--- |
| **`auth`** | `8180` | `keycloak_db` | User authentication, realm management (`ecoschool`), and JWT role assignment. |
| **`school`** | `8081` | `school_db` | **CRUD** on `SchoolClass` (`schoolName`, `governorate`, `className`, `studentCount`). |
| **`quiz`** | `8082` | `quiz_db` | **CRUD** on `QuizQuestion`. Publishes `QuizCompletedEvent` to RabbitMQ. |
| **`action`** | `8083` | `action_db` | **CRUD** on `EcoAction` (`WATER`, `WASTE`, `ENERGY`). Validates `classId` via OpenFeign and publishes `ActionLoggedEvent`. |
| **`tip`** | `8084` | `tip_db` | **CRUD** on `EcoTip` (`title`, `category`, `content`, `targetGrade`). |
| **`reward`** *(Advanced)* | `8085` | `reward_db` | **CRUD** on `ClassReward` + **Async Event Consumer & Analytics** (calculates points, upgrades `BRONZE`/`SILVER`/`GOLD` badges, and computes governorate leaderboards). |

*(See `documentation/diagrams/` for Architecture, Whole-Domain Class, and Bounded-Context Class diagrams.)*

---

## 📂 6. Repository Structure

```text
ecoschool/
├── backend/
│   ├── configserver/            # Spring Cloud Config Server (:8888)
│   ├── eureka/                  # Netflix Eureka Discovery Server (:8761)
│   ├── gateway/                 # Spring Cloud API Gateway (:8080)
│   └── microservices/
│       ├── auth/                # Keycloak realm & security setup (:8180)
│       ├── school/              # MS1: Schools & Classes CRUD (:8081)
│       ├── quiz/                # MS2: Eco-Quizzes CRUD (:8082)
│       ├── action/              # MS3: Eco-Actions CRUD (:8083)
│       ├── tip/                 # MS4: Saving Tips CRUD (:8084)
│       └── reward/              # MS5: Rewards, Badges & Analytics (:8085)
├── frontend/                    # Angular Web Application (:4200)
├── documentation/
│   ├── diagrams/                # PlantUML / PNG Architecture & UML Diagrams
│   └── presentation/            # Session 4 & Final Defense Slides
└── README.md
