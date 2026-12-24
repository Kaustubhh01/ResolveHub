
# ResolveHub

Enterprise IT Service Management and Workflow Automation Platform.

## Overview

ResolveHub is a Java full-stack application designed to streamline
organizational IT support through centralized ticket management,
role-based access, SLA tracking and workflow automation.

## Technology Stack

### Backend
- Java 21 (compilation target)
- Spring Boot 4.2.1
- Spring MVC
- Maven
- Spring Boot Actuator

### Frontend
- React
- TypeScript
- Vite
- ESLint
- Node.js 24 LTS

### Planned Integrations
- Spring Security and JWT
- MySQL and Flyway
- Docker
- GitHub Actions
- Vercel, Render and TiDB Cloud

## Planned Features

- Role-based authentication and authorization
- IT support ticket management
- Ticket assignment and priority management
- Automated SLA tracking
- Notifications and audit history
- Analytics dashboard
- Administration module

## Project Structure

- backend/ - Spring Boot REST API
- frontend/ - React application
- docs/ - Project documentation
- infra/ - Deployment configuration

## Local Development

Backend: run `mvnw.cmd spring-boot:run` from backend/

Frontend: run `npm ci` and `npm run dev` from frontend/

## Local URLs

- Backend: http://localhost:8080
- Frontend: http://localhost:5173
- Health check: http://localhost:8080/actuator/health

## Development Status

Day 1: Project initialization completed.

This project is being developed as part of a 20-day Java
full-stack development sprint.

## Author

Kaustubh Bhoir
