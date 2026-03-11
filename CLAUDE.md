# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a full-stack movie ticket booking system with separate frontend (Vue 3) and backend (Spring Boot 3.2) applications.

- **Frontend**: `/frontend/` - Vue 3 + Vite + Pinia + Element Plus with Neo-Brutalist design
- **Backend**: `/backend/` - Spring Boot 3.2 + MyBatis-Plus + MySQL + Redis + JWT

## Development Commands

### Backend (requires JDK 17)
```bash
cd backend

# Set JAVA_HOME if needed (Mac Homebrew OpenJDK 17)
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18

# Build
mvn clean package -DskipTests

# Run
java -jar target/movie-ticket-system-1.0.0.jar

# Or use Maven
mvn spring-boot:run
```

### Frontend
```bash
cd frontend

# Install dependencies
npm install

# Development server (runs on http://localhost:5173)
npm run serve
# Note: The actual dev server uses Vite, check package.json scripts

# Build for production
npm run build

# Lint
npm run lint
```

### Database
```bash
# MySQL 8.0+ required
# Database: movie_ticket_system
# No password by default (root user)

# Apply migrations
mysql -u root movie_ticket_system < backend/src/main/resources/db/[filename].sql
```

## Architecture

### Backend Architecture

**Layer Structure**: Controller → Service → Mapper → Entity

- **`controller/`**: REST API endpoints. Uses `@RestController` with `/api` prefix
- **`service/` & `service/impl/`**: Business logic layer
- **`mapper/`**: MyBatis-Plus data access layer
- **`domain/entity/`**: Database entities with `@TableName` annotations
- **`domain/dto/`**: Data Transfer Objects for API requests
- **`domain/vo/`**: View Objects for API responses

**Key Patterns**:
- MyBatis-Plus for ORM with auto-generated CRUD methods
- JWT-based stateless authentication (7-day expiration)
- Role-based access control: `USER` and `ADMIN`
- `SecurityUtils.getCurrentUserId()` for authenticated user context
- Redis used for seat locking during booking

### Frontend Architecture

**State Management**: Pinia stores in `/frontend/src/store/`
- `useUserStore`: User authentication, profile, VIP status, admin role

**Routing**: Vue Router 4 in `/frontend/src/router/index.js`
- Protected routes use `meta: { requiresAuth: true }`
- Admin routes use `meta: { requiresAdmin: true }`

**API Layer**: `/frontend/src/api/` - Axios-based modules for each backend controller

**Views**: `/frontend/src/views/` - Page components using Vue 3 Composition API with `<script setup>`

### Authentication Flow

1. User logs in via `/api/auth/login`
2. Backend returns JWT token and user info with `role` field
3. Frontend stores token in localStorage and updates userStore
4. Axios interceptor adds `Authorization: Bearer <token>` to requests
5. Backend validates JWT via `JwtUtils` and injects user context via `SecurityUtils`

### Database Schema

**Core Tables**:
- `sys_user`: User accounts with role field (USER/ADMIN)
- `movie`, `cinema`, `hall`, `movie_schedule`: Movie and showtime data
- `orders`, `payment_record`, `seat_status`: Booking and payment
- `vip_member`, `user_coupon`, `coupon_template`: Membership and promotions
- `movie_review`, `review_like`: Reviews with like functionality

**Important**:
- `seat_status` tracks seat availability per schedule
- `orders.seats` stores JSON array: `[{"row":3,"col":4}]`
- `movie_review.like_count` and `review_like` table for review likes

### Admin System

Admin functions are in dedicated `AdminController` with `/api/admin/*` endpoints:
- Statistics dashboard
- User management (enable/disable)
- Movie CRUD operations
- Schedule management
- Order viewing
- Review moderation

Frontend admin panel: `/frontend/src/views/Admin.vue` (only accessible to ADMIN role)

### Lombok Configuration

**Critical**: This project uses Lombok 1.18.30 with Java 17. The `pom.xml` has explicit `annotationProcessorPaths` configuration:

```xml
<annotationProcessorPaths>
  <path>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
  </path>
</annotationProcessorPaths>
```

If you encounter Lombok compilation errors with newer Java versions, use JDK 17:
```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18
```

### API Documentation

Knife4j (Swagger UI) available at: `http://localhost:8080/api/doc.html`

### Known Issues & Workarounds

1. **Lombok + Java 17+**: Use JDK 17 specifically, not JDK 25+
2. **User create_time**: Missing `MetaObjectHandler`, set manually or use DB defaults
3. **Frontend dev server**: Check if using Vite or Vue CLI - run `npm run serve` or `npm run dev`

### Testing Accounts

- **Admin**: username=`admin2`, password=`admin123`
- **Regular User**: Create via registration or use existing test users
