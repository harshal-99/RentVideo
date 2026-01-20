# RentVideo API Documentation

REST API documentation for the RentVideo online video rental system.

## Base URL
```
http://localhost:8080/api
```

## Authentication
The API uses **HTTP Basic Authentication**. Include credentials in the `Authorization` header:
```
Authorization: Basic base64(email:password)
```

---

## Endpoints

### Authentication

#### Register User
Creates a new user account.

```
POST /api/auth/register
```

**Access:** Public

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| email | string | Yes | Valid email address (unique) |
| password | string | Yes | Minimum 6 characters |
| firstName | string | Yes | User's first name |
| lastName | string | Yes | User's last name |
| role | string | No | `CUSTOMER` (default) or `ADMIN` |

**Response:** `201 Created`
```json
{
  "id": "507f1f77bcf86cd799439011",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

**Errors:**
- `400 Bad Request` - Validation errors
- `409 Conflict` - Email already registered

---

#### Login
Authenticates a user and returns user information.

```
POST /api/auth/login
```

**Access:** Public

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| email | string | Yes | Registered email address |
| password | string | Yes | User's password |

**Response:** `200 OK`
```json
{
  "id": "507f1f77bcf86cd799439011",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

**Errors:**
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Invalid credentials

---

### Videos

#### List All Videos
Returns a list of all videos in the system.

```
GET /api/videos
```

**Access:** Authenticated (CUSTOMER, ADMIN)

**Response:** `200 OK`
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "title": "The Matrix",
    "director": "Wachowskis",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "title": "Inception",
    "director": "Christopher Nolan",
    "genre": "Sci-Fi",
    "availabilityStatus": true
  }
]
```

**Errors:**
- `401 Unauthorized` - Not authenticated

---

#### Get Video by ID
Returns a single video by its ID.

```
GET /api/videos/{id}
```

**Access:** Authenticated (CUSTOMER, ADMIN)

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | string | MongoDB ObjectId |

**Response:** `200 OK`
```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "The Matrix",
  "director": "Wachowskis",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

**Errors:**
- `401 Unauthorized` - Not authenticated
- `404 Not Found` - Video not found

---

#### Create Video
Creates a new video entry.

```
POST /api/videos
```

**Access:** ADMIN only

**Request Body:**
```json
{
  "title": "The Matrix",
  "director": "Wachowskis",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| title | string | Yes | Video title |
| director | string | Yes | Director name |
| genre | string | Yes | Video genre |
| availabilityStatus | boolean | No | Availability (default: true) |

**Response:** `201 Created`
```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "The Matrix",
  "director": "Wachowskis",
  "genre": "Sci-Fi",
  "availabilityStatus": true
}
```

**Errors:**
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Not authenticated
- `403 Forbidden` - Not an admin

---

#### Update Video
Updates an existing video.

```
PUT /api/videos/{id}
```

**Access:** ADMIN only

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | string | MongoDB ObjectId |

**Request Body:**
```json
{
  "title": "The Matrix Reloaded",
  "director": "Wachowskis",
  "genre": "Sci-Fi",
  "availabilityStatus": false
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| title | string | Yes | Video title |
| director | string | Yes | Director name |
| genre | string | Yes | Video genre |
| availabilityStatus | boolean | No | Availability status |

**Response:** `200 OK`
```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "The Matrix Reloaded",
  "director": "Wachowskis",
  "genre": "Sci-Fi",
  "availabilityStatus": false
}
```

**Errors:**
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Not authenticated
- `403 Forbidden` - Not an admin
- `404 Not Found` - Video not found

---

#### Delete Video
Deletes a video from the system.

```
DELETE /api/videos/{id}
```

**Access:** ADMIN only

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | string | MongoDB ObjectId |

**Response:** `204 No Content`

**Errors:**
- `401 Unauthorized` - Not authenticated
- `403 Forbidden` - Not an admin
- `404 Not Found` - Video not found

---

## Error Responses

All error responses follow this format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/auth/register",
  "timestamp": "2024-01-15T10:30:00",
  "fieldErrors": [
    {
      "field": "email",
      "message": "Invalid email format"
    }
  ]
}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 204 | No Content - Request successful, no response body |
| 400 | Bad Request - Validation error or malformed request |
| 401 | Unauthorized - Authentication required or invalid credentials |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Resource already exists (e.g., duplicate email) |
| 500 | Internal Server Error - Unexpected server error |

---

## Data Models

### User
| Field | Type | Description |
|-------|------|-------------|
| id | string | MongoDB ObjectId (auto-generated) |
| email | string | Unique email address |
| firstName | string | User's first name |
| lastName | string | User's last name |
| role | enum | `CUSTOMER` or `ADMIN` |

### Video
| Field | Type | Description |
|-------|------|-------------|
| id | string | MongoDB ObjectId (auto-generated) |
| title | string | Video title |
| director | string | Director name |
| genre | string | Video genre |
| availabilityStatus | boolean | Rental availability |

---

## Role-Based Access Control

| Endpoint | CUSTOMER | ADMIN |
|----------|----------|-------|
| POST /api/auth/register | Public | Public |
| POST /api/auth/login | Public | Public |
| GET /api/videos | Yes | Yes |
| GET /api/videos/{id} | Yes | Yes |
| POST /api/videos | No | Yes |
| PUT /api/videos/{id} | No | Yes |
| DELETE /api/videos/{id} | No | Yes |

---

## Example Usage with cURL

### Register a new user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

### List all videos (authenticated)
```bash
curl -X GET http://localhost:8080/api/videos \
  -u "john@example.com:password123"
```

### Create a video (admin only)
```bash
curl -X POST http://localhost:8080/api/videos \
  -H "Content-Type: application/json" \
  -u "admin@example.com:adminpassword" \
  -d '{
    "title": "The Matrix",
    "director": "Wachowskis",
    "genre": "Sci-Fi"
  }'
```

### Update a video (admin only)
```bash
curl -X PUT http://localhost:8080/api/videos/507f1f77bcf86cd799439011 \
  -H "Content-Type: application/json" \
  -u "admin@example.com:adminpassword" \
  -d '{
    "title": "The Matrix Reloaded",
    "director": "Wachowskis",
    "genre": "Sci-Fi",
    "availabilityStatus": false
  }'
```

### Delete a video (admin only)
```bash
curl -X DELETE http://localhost:8080/api/videos/507f1f77bcf86cd799439011 \
  -u "admin@example.com:adminpassword"
```
