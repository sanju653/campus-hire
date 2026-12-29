# CampusHire

A full-stack **campus placement management platform** built for **Students**, **Recruiters**, and **TPO / Admins**. It covers the complete hiring lifecycle — from student profiles and automated eligibility checks to placement drives, interview scheduling, offers, analytics, and Gemini-powered career tools.

---

## Key Features

### Role-Based Access (Student, Recruiter, TPO/Admin)
- **Authentication & Security:** JWT access tokens (15 min) with refresh tokens (7 days), Google & GitHub OAuth2 login, email verification, and forgot/reset password flow.
- **Remember Me:** Client-side session persistence using `localStorage` (persists across browser restarts) vs. `sessionStorage` (clears on tab close).
- **Theme Support:** Light and dark glassmorphism UI themes.

### Core Placement Workflows
- **Student Profiles:** Academic details, skills, projects, experience, certifications, social links, and PDF resume upload (parsed via Apache PDFBox).
- **Jobs & 7-Point Eligibility Engine:** Automated eligibility checks (CGPA, backlogs, department, batch year, etc.), job bookmarking, and match-score sorting.
- **Applications & Shortlisting:** One-click student applications, applicant search/filtering, and single or bulk status updates for recruiters/TPO.
- **Placement Drives:** Drive creation, student registration, and attendance check-in.
- **Interviews & Offers:** Round setup, interview scheduling/rescheduling, feedback submission, offer tracking, and in-app + async email notifications.
- **TPO Analytics & Admin Controls:** Placement analytics dashboard (Recharts), user account activation/suspension/deactivation, role management, and academic master data (colleges, departments, batches).

### AI Career Suite (Google Gemini API)
- **ATS Resume Analyzer:** Scores resumes against specific job postings.
- **Skill-Gap Analyzer:** Generates a 4-week learning roadmap for a target role.
- **Mock Interview Generator:** Creates job-specific interview preparation questions.
- Includes a **dynamic heuristic fallback** if no Gemini API key is configured or models are unavailable.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 4.2, Spring Security (JWT + OAuth2), Spring Data JPA, Spring Mail, Apache PDFBox |
| **Frontend** | React 19, TypeScript, Vite, Zustand, React Router, Axios, Bootstrap 5, Framer Motion, Recharts, Lucide Icons |
| **Database** | MySQL |
| **AI** | Google Gemini API (with multi-model cascade & heuristic fallback) |

---

## Project Structure

```text
smartplacement/
├── backend/
│   └── smartplacement/       # Spring Boot REST API (port 8080)
│       ├── src/main/java/    # Controllers, Services, Entities, DTOs, Security
│       └── src/main/resources/application.properties
├── frontend/
│   └── vite-project/         # React + TypeScript + Vite UI (port 5173)
│       └── src/              # Pages, Components, Services, Store, Styles
└── .gitignore
```

---

## Getting Started

### Prerequisites
- **Java 17+**
- **Node.js 18+** & npm
- **MySQL 8+**

### 1. Database Setup
Create a MySQL database:
```sql
CREATE DATABASE smartplacement;
```

### 2. Backend Environment Variables
Configure these as environment variables (e.g., in IntelliJ Run Configurations or your OS environment):

| Variable | Description | Default / Example |
| :--- | :--- | :--- |
| `DB_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/smartplacement` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(set your local password)* |
| `JWT_SECRET` | 256-bit secret key for signing JWTs | *(generate a strong secret)* |
| `FRONTEND_URL` | Frontend origin for emails & OAuth2 redirect | `http://localhost:5173` |
| `GEMINI_API_KEY` | Google AI Studio API key *(optional)* | Fallback runs if unset |
| `GEMINI_API_MODELS` | Comma-separated Gemini model cascade *(optional)* | `gemini-3.5-flash,gemini-flash-latest,...` |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Google OAuth2 credentials *(optional)* | — |
| `GITHUB_CLIENT_ID` / `GITHUB_CLIENT_SECRET` | GitHub OAuth2 credentials *(optional)* | — |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Gmail SMTP + App Password *(optional)* | — |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Default admin seeder *(optional)* | Override in production |

### 3. Run the Backend
```powershell
cd backend/smartplacement
./mvnw spring-boot:run
```
API runs at `http://localhost:8080/api/v1`.

### 4. Run the Frontend
Create `frontend/vite-project/.env`:
```env
VITE_API_URL=http://localhost:8080/api/v1
```
Then install dependencies and start Vite:
```powershell
cd frontend/vite-project
npm install
npm run dev
```
App runs at `http://localhost:5173`.

---

## Notes
- Never commit real secrets (`.env`, `.idea/workspace.xml`, API keys, or OAuth secrets) to Git.
- Internal folder, Java package, and database names remain `smartplacement`, while the application branding and repository are **CampusHire**.
