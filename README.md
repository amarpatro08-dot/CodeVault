# CodeVault

**Collaborative Code Snippet Manager** – A full-stack web application for saving, versioning, and sharing code snippets.

![Tech Stack](https://img.shields.io/badge/Java-Spring%20Boot-blue) ![React](https://img.shields.io/badge/React-TypeScript-61dafb) ![Database](https://img.shields.io/badge/DB-PostgreSQL%20%7C%20H2-336791)

## Features

- User authentication (JWT)
- Create, edit, and delete snippets
- Version history per snippet
- Share with read/write access
- Search and tag filter
- Monaco Editor with syntax highlighting

## Tech Stack

| Layer    | Technology                     |
|----------|--------------------------------|
| Backend  | Java, Spring Boot 3, JWT       |
| Frontend | React, TypeScript, Tailwind    |
| Database | PostgreSQL / H2                |

## How to Run

1. Copy `application-example.properties` to `application.properties`.
2. Start backend:
   ./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
   
