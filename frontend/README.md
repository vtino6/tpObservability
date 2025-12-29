# User Profiling Frontend

React frontend application for the User Profiling Backend.

## Features

- **User Profiles**: View all user profiles with statistics and operation breakdowns
- **Users**: Create new users
- **Products**: View, create, update, and delete products

## Prerequisites

- Node.js (v14 or higher)
- npm or yarn
- Backend application running on `http://localhost:8080`

## Installation

```bash
cd frontend
npm install
```

## Running the Application

```bash
npm start
```

The application will start on `http://localhost:3000`

## API Endpoints

The frontend consumes the following REST API endpoints:

- `GET /api/profiles` - Get all profiles
- `GET /api/profiles/{userId}` - Get specific profile
- `POST /api/profiles/generate` - Generate profiles
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create user
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

## Project Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── components/
│   │   ├── Profiles.js
│   │   ├── Users.js
│   │   └── Products.js
│   ├── services/
│   │   └── api.js
│   ├── App.js
│   ├── index.js
│   └── index.css
├── package.json
└── README.md
```

