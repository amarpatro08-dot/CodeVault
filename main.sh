#!/bin/bash
# CodeVault - Start backend and frontend concurrently

# Start Spring Boot in background
mvn -q spring-boot:run &
BACKEND_PID=$!

# Install frontend deps and start dev server
cd frontend
npm install
npm run dev &
FRONTEND_PID=$!

# Wait for both (Ctrl+C will kill the script and children)
wait $BACKEND_PID $FRONTEND_PID
