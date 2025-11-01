Advanced Backend (Node.js + Express + MySQL + JWT)
-------------------------------------------------
Features:
  - User authentication (register/login) with JWT
  - Role-based protection (admin-only delete)
  - Orders CRUD with search, filter, sorting, pagination
  - Statistics endpoint for dashboard overview
  - Seed script to create admin user and sample data

Setup:
  1. Install dependencies:
     npm install
  2. Create a MySQL database (or let the server create tables).
     You can run backend/db.sql manually.
  3. Copy .env.example to .env and set credentials.
  4. Seed sample data:
     npm run seed
  5. Start server:
     npm run start
