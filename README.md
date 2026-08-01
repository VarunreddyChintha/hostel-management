# Academic ERP System

A full-stack Academic ERP System for hostel management built with Spring Boot (backend) and React + TypeScript (frontend), featuring Google OAuth2 authentication for employee access.

## Features

- 🏠 **Hostel Management**: Create and manage hostels
- 🛏️ **Room Management**: Manage rooms with capacity, gender-based allocation, and status tracking
- 👥 **Student Management**: CRUD operations for students with gender information
- 📋 **Room Allocation**: Allocate rooms to students with gender validation
- 🔐 **Google OAuth2 Authentication**: Secure employee login with email-based access control
- 📊 **Allocation Tracking**: View and manage active room allocations
- 🎯 **Student Allocation Page**: Dedicated interface for allocating unallocated students

## Tech Stack

### Backend
- Spring Boot 4.0.0
- Spring Security with OAuth2
- Spring Data JPA / Hibernate
- MySQL Database
- Swagger/OpenAPI for API documentation

### Frontend
- React 18 with TypeScript
- Vite for build tooling
- React Router for navigation
- Axios for API calls

## Prerequisites

- Java 17 or higher
- Node.js 16+ and npm
- MySQL 8.0+
- Google Cloud Console account (for OAuth2)

## Setup Instructions

### 1. Database Setup

Create a MySQL database:
```sql
CREATE DATABASE hostel_management;
```

### 2. Backend Configuration

1. Copy `backend/src/main/resources/application.properties.example` to `application.properties`
2. Update the following in `application.properties`:
   - Database credentials (username, password)
   - Google OAuth2 Client ID and Client Secret

### 3. Google OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable Google+ API
4. Create OAuth 2.0 credentials:
   - Application type: Web application
   - Authorized redirect URI: `http://localhost:8080/oauth2/callback`
5. Copy Client ID and Client Secret to `application.properties`

**Important**: Only emails starting with "employee" can access the system.

### 4. Run Backend

```bash
cd backend
./mvnw spring-boot:run
```

Backend will run on `http://localhost:8080`

### 5. Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend will run on `http://localhost:3000`

## API Documentation

Once the backend is running, access Swagger UI at:
- `http://localhost:8080/swagger-ui.html`

## Project Structure

```
hostel_management/
├── backend/
│   ├── src/main/java/com/example/hostel_management/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # Data repositories
│   │   ├── service/        # Business logic
│   │   └── security/       # Security filters
│   └── src/main/resources/
│       └── application.properties.example
├── frontend/
│   ├── src/
│   │   ├── pages/          # React pages
│   │   ├── services/       # API services
│   │   └── types/          # TypeScript types
│   └── package.json
└── README.md
```

## Key Features Details

### Gender-Based Room Allocation
- Male students can only be allocated to male rooms
- Female students can only be allocated to female rooms
- Validation enforced at both frontend and backend

### Employee Authentication
- Google OAuth2 login required
- Only emails starting with "employee" are allowed
- ID token stored in HTTP-only cookie
- Session-based access token management

### Room Status
- Available: Room has vacancy
- Full: Room is at capacity
- Occupied: Room has active allocations

## API Endpoints

### Authentication
- `GET /login` - Initiate Google OAuth login
- `GET /oauth2/callback` - OAuth callback handler
- `GET /api/auth/user` - Get current authenticated user
- `POST /signout` - Logout

### Students
- `GET /api/students` - List all students
- `POST /api/students` - Create student
- `GET /api/students/{id}` - Get student by ID
- `PUT /api/students/{id}` - Update student
- `DELETE /api/students/{id}` - Delete student

### Rooms
- `GET /api/rooms` - List all rooms
- `GET /api/rooms/available` - List available rooms
- `POST /api/rooms` - Create room
- `GET /api/rooms/{id}` - Get room by ID
- `PUT /api/rooms/{id}` - Update room
- `DELETE /api/rooms/{id}` - Delete room

### Allocations
- `GET /api/allocations` - List all active allocations
- `POST /api/rooms/{roomId}/allocations` - Allocate room to student
- `POST /api/allocations/{allocationId}/release` - Release allocation

### Student Allocation
- `GET /api/student-allocation/unallocated-students` - List unallocated students
- `GET /api/student-allocation/students/{studentId}/available-rooms` - Get available rooms for student
- `POST /api/student-allocation/students/{studentId}/allocate` - Allocate room to student

## Security Notes

- Never commit `application.properties` with real credentials
- Use environment variables or secure vaults in production
- OAuth2 credentials should be kept secure
- Database credentials should not be in version control

## License

MIT License

## Author

Hostel Management System

