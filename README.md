# City Weather Report App

A Java full stack web app. Registered users search the weather of any city, see their search history, and open or download a weather report (PDF and CSV).

## Tech stack
- Frontend: HTML, CSS, JavaScript
- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA
- Database: Supabase (PostgreSQL)
- Weather data: OpenWeatherMap API

## Features
- User registration and login (BCrypt passwords, Spring Security)
- Live weather search by city
- Search history saved per user
- Report page with PDF, CSV and print options

## Setup

### 1. Requirements
Java 17 or higher, a Supabase project, an OpenWeatherMap API key, and VS Code with the Live Server extension.

### 2. Configure the backend
Edit `backend/src/main/resources/application.properties` and set your Supabase pooler host and username on the `spring.datasource.url` and `spring.datasource.username` lines. The password and API key are read from environment variables.

### 3. Run the backend
The backend runs on http://localhost:8080.

### 4. Run the frontend
Open `frontend/login.html` with Live Server (port 5500), register a user, and log in.

## API endpoints
| Method | Endpoint | Auth |
|---|---|---|
| POST | /api/auth/register | No |
| GET | /api/me | Yes |
| GET | /api/weather?city= | Yes |
| GET | /api/history | Yes |
| GET | /api/export/csv | Yes |

## Security note
Secrets are never stored in the code. Set them as environment variables.
