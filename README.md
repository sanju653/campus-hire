# 🎓 CampusHire

> A full-stack **campus placement management platform** built for **Students**, **Recruiters**, and **TPO / Admins** — covering the complete hiring lifecycle from student profiles and automated eligibility checks to placement drives, interviews, offers, analytics, and Gemini-powered career tools.

<p align="left">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/React-19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React 19" />
  <img src="https://img.shields.io/badge/TypeScript-6-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript" />
  <img src="https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite" />
  <img src="https://img.shields.io/badge/MySQL-8+-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
  <img src="https://img.shields.io/badge/Gemini_API-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Gemini API" />
</p>

---

## ✨ Key Features

### 🔐 Authentication & Role-Based Access
- **3 Dedicated Roles:** Student, Recruiter, and TPO / Admin.
- **Security:** JWT access tokens (15 min) + refresh tokens (7 days), Google & GitHub OAuth2 login, email verification, and forgot/reset password flow.
- **Remember Me:** Switches between `localStorage` (stays signed in across browser restarts) and `sessionStorage` (clears when the tab closes).
- **Modern UI:** Responsive light and dark glassmorphism themes.

### 💼 Core Placement Workflows
- **👤 Student Profiles:** Academic details, skills, projects, experience, certifications, social links, and PDF resume upload (parsed via Apache PDFBox).
- **✅ 7-Point Eligibility Engine:** Automated checks across CGPA, backlogs, department, batch year, and more — plus job bookmarking and match-score sorting.
- **📄 Applications & Shortlisting:** One-click applications, applicant search/filters, and single or bulk status updates for recruiters and TPO.
- **📅 Placement Drives:** Drive creation, student registration, and attendance check-in.
- **🎤 Interviews & Offers:** Round setup, interview scheduling/rescheduling, feedback submission, offer tracking, and in-app + async email notifications.
- **📊 TPO Analytics & Admin Controls:** Placement analytics dashboard (Recharts), account status & role management, and master data (colleges, departments, batches).

### 🤖 AI Career Suite (Google Gemini API)
- **📝 ATS Resume Analyzer:** Scores resumes against specific job postings with actionable insights.
- **🧭 Skill-Gap Analyzer:** Builds a tailored 4-week learning roadmap for a target role.
- **💡 Mock Interview Generator:** Produces job-specific interview preparation questions.
- **🛡️ Graceful Fallback:** Automatically switches to a built-in dynamic heuristic engine when no API key is set or models are unavailable.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **☕ Backend** | Java 17, Spring Boot 4.2, Spring Security (JWT + OAuth2), Spring Data JPA, Spring Mail, Apache PDFBox |
| **⚛️ Frontend** | React 19, TypeScript, Vite, Zustand, React Router, Axios, Bootstrap 5, Framer Motion, Recharts, Lucide Icons |
| **🗄️ Database** | MySQL |
| **✨ AI** | Google Gemini API (multi-model cascade + heuristic fallback) |

---

## 📁 Project Structure

```text
smartplacement/
├── backend/
│   └── smartplacement/       # ☕ Spring Boot REST API (port 8080)
│       ├── src/main/java/    # Controllers, Services, Entities, DTOs, Security
│       └── src/main/resources/application.properties
├── frontend/
│   └── vite-project/         # ⚛️ React + TypeScript + Vite UI (port 5173)
│       └── src/              # Pages, Components, Services, Store, Styles
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+**
- **Node.js 18+** & npm
- **MySQL 8+**

### 1️⃣ Database Setup
Create a MySQL database:
```sql
CREATE DATABASE smartplacement;
```

### 2️⃣ Backend Environment Variables
Set these environment variables (in IntelliJ Run Configurations or your OS environment):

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

### 3️⃣ Run the Backend
```powershell
cd backend/smartplacement
./mvnw spring-boot:run
```
API runs at `http://localhost:8080/api/v1`.

### 4️⃣ Run the Frontend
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

## 📌 Note
- Internal folder, Java package, and database names remain `smartplacement`, while the application branding and repository are **CampusHire**.
