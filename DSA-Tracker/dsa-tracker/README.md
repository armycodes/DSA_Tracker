# DSA Tracker 🧠

A full-stack **company-wise DSA problem tracker** with JWT auth, progress tracking, coding diary, streak system, and stats dashboard.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2, Spring Security, JWT |
| Database | PostgreSQL (prod) / H2 (dev) |
| Frontend | React 18, Vite, Zustand, React Router v6 |
| Deployment | Docker, Docker Compose, Nginx |

---

## Features

- 🔐 JWT authentication (register/login)
- 🏢 120+ problems seeded across Google, Amazon, Meta, Microsoft, Apple, Netflix
- 🔍 Filter by company, difficulty, topic, frequency tag, keyword search
- ✅ Mark problems as Solved / Attempted / Not Started
- 🔖 Bookmark problems & mark for revisit
- 📝 Per-problem notes
- 🔥 Daily streak tracker
- 📓 Coding diary with mood, focus, study time
- 📊 Stats dashboard (by company, topic, difficulty)

---

## Project Structure

```
dsa-tracker/
├── backend/                 # Spring Boot API
│   ├── src/main/java/com/dsatracker/
│   │   ├── config/          # Security, CORS, DataSeeder, GlobalExceptionHandler
│   │   ├── controller/      # REST controllers (Auth, Problems, Progress, Diary)
│   │   ├── dto/             # Request/Response DTOs with validation
│   │   ├── entity/          # JPA entities (User, Problem, UserProgress, DiaryEntry)
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── security/        # JWT utils & filter
│   │   └── service/         # Business logic (AuthService, ProblemService, DiaryService)
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                # React + Vite SPA
│   ├── src/
│   │   ├── components/      # Layout, Sidebar
│   │   ├── pages/           # Dashboard, ProblemsPage, DiaryPage, StatsPage
│   │   ├── store/           # Zustand auth store
│   │   └── utils/           # Axios API client
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml
├── .env.example
└── .github/workflows/deploy.yml
```

---

## Local Development (without Docker)

### Prerequisites
- Java 17+
- Node.js 20+
- Maven 3.9+

### 1. Backend

```bash
cd backend
mvn spring-boot:run
# Runs on http://localhost:8080
# H2 console: http://localhost:8080/h2-console
# Auto-seeds 120+ problems on first run
```

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
# Runs on http://localhost:3000
# Proxies /api/* → http://localhost:8080
```

---

## Docker Deployment (Recommended)

### 1. Clone & configure

```bash
git clone https://github.com/YOUR_USERNAME/dsa-tracker.git
cd dsa-tracker
cp .env.example .env
```

Edit `.env`:
```env
DB_PASSWORD=your_strong_password
JWT_SECRET=your_64_char_base64_secret   # openssl rand -base64 64
CORS_ORIGINS=http://localhost
```

### 2. Run

```bash
docker compose up -d --build
```

- Frontend: http://localhost
- Backend API: http://localhost:8080
- H2 Console (dev): http://localhost:8080/h2-console

### 3. Stop

```bash
docker compose down          # keep data
docker compose down -v       # also delete database
```

---

## Deploying to a VPS (DigitalOcean / AWS EC2 / Hetzner)

### Step 1 — Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/YOUR_USERNAME/dsa-tracker.git
git push -u origin main
```

### Step 2 — Set up server

```bash
# On your VPS (Ubuntu 22.04)
sudo apt update && sudo apt upgrade -y

# Install Docker
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER
newgrp docker

# Install Docker Compose plugin
sudo apt install docker-compose-plugin -y
```

### Step 3 — Clone & deploy on server

```bash
git clone https://github.com/YOUR_USERNAME/dsa-tracker.git
cd dsa-tracker
cp .env.example .env
nano .env   # fill in your secrets
docker compose up -d --build
```

### Step 4 — Add a domain (optional)

Install Nginx + Certbot on the host (not inside Docker):

```bash
sudo apt install nginx certbot python3-certbot-nginx -y
```

Create `/etc/nginx/sites-available/dsatracker`:
```nginx
server {
    server_name yourdomain.com;
    location / {
        proxy_pass http://localhost:80;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

```bash
sudo ln -s /etc/nginx/sites-available/dsatracker /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
sudo certbot --nginx -d yourdomain.com   # free HTTPS
```

Update `.env`:
```env
CORS_ORIGINS=https://yourdomain.com
```

```bash
docker compose up -d --build
```

---

## Deploying to Railway (Easiest)

Railway can deploy both services from one repo.

1. Go to [railway.app](https://railway.app) → New Project → Deploy from GitHub
2. Add a **PostgreSQL** plugin
3. Add backend service → set root directory to `backend/`
4. Set environment variables:
   ```
   DB_URL=${{Postgres.DATABASE_URL}}
   JWT_SECRET=<generate one>
   CORS_ORIGINS=https://your-frontend.up.railway.app
   SPRING_JPA_HIBERNATE_DDL_AUTO=update
   ```
5. Add frontend service → set root directory to `frontend/`
6. Update `CORS_ORIGINS` in backend with the frontend Railway URL

---

## Deploying Frontend to Vercel + Backend to Render

### Backend → Render

1. New Web Service → connect GitHub repo
2. Root directory: `backend`
3. Build command: `mvn clean package -DskipTests`
4. Start command: `java -jar target/*.jar`
5. Add env vars:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (use Render's free PostgreSQL)
   - `JWT_SECRET`
   - `CORS_ORIGINS=https://your-app.vercel.app`

### Frontend → Vercel

1. Import GitHub repo → set root to `frontend`
2. Framework: Vite
3. Add env variable: `VITE_API_URL=https://your-backend.onrender.com`
4. Update `src/utils/api.js` baseURL to use `import.meta.env.VITE_API_URL`

---

## API Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | ❌ | Register |
| POST | `/api/auth/login` | ❌ | Login → JWT |
| GET | `/api/problems` | ✅ | List problems (filters) |
| GET | `/api/problems/:id` | ✅ | Get problem |
| GET | `/api/problems/companies` | ✅ | All companies |
| GET | `/api/problems/topics` | ✅ | All topics |
| POST | `/api/progress` | ✅ | Update problem progress |
| GET | `/api/progress/stats` | ✅ | User stats |
| GET | `/api/diary` | ✅ | List diary entries |
| POST | `/api/diary` | ✅ | Create entry |
| PUT | `/api/diary/:id` | ✅ | Update entry |
| DELETE | `/api/diary/:id` | ✅ | Delete entry |

---

## Generate a Secure JWT Secret

```bash
openssl rand -base64 64
```

Paste the output as `JWT_SECRET` in your `.env`.

---

## License

MIT
