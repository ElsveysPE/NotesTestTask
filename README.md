# Notes Test Task - RESTful API

Spring Boot & MongoDB application for managing personal notes.

## Prerequisites

- Docker Desktop
- Docker Compose

## Running the Application

1. **Start the application:**
   ```bash
   docker-compose up --build
   ```

2. **Access the API:**
    - Base URL: `http://localhost:8081/api/notes`

3. **Stop the application:**
   ```bash
   docker-compose down
   ```

## API Endpoints

### Create Note
**POST** `/api/notes`

Creates a new note.

Request body:
```json
{
  "title": "Meeting Notes",
  "text": "Discuss project timeline and deliverables",
  "tags": ["BUSINESS", "IMPORTANT"]
}
```

Response: `200 OK` with created note including `id` and `createdDate`.

**Validation:**
- `title` is required (cannot be null or empty)
- `text` is required (cannot be null or empty)
- `tags` are optional. Allowed values: `BUSINESS`, `PERSONAL`, `IMPORTANT`

---

### List Notes
**GET** `/api/notes?page=0&size=10&tags=BUSINESS,PERSONAL`

Lists notes with pagination and optional tag filtering.

Query parameters:
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 10) - Page size
- `tags` (optional) - Filter by tags (comma-separated)

Response: Paginated list showing only `id`, `title`, and `createdDate`. Notes sorted by creation date (newest first).

Example response:
```json
{
  "content": [
    {
      "id": "507f1f77bcf86cd799439011",
      "title": "Meeting Notes",
      "createdDate": "2025-11-02T14:30:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

---

### Get Note
**GET** `/api/notes/{id}`

Retrieves a single note with full details including text.

Response: `200 OK` with complete note details.

Error: `404 Not Found` if note doesn't exist.

---

### Update Note
**PUT** `/api/notes/{id}`

Updates an existing note.

Request body:
```json
{
  "title": "Updated Title",
  "text": "Updated text content",
  "tags": ["PERSONAL"]
}
```

Response: `200 OK` with updated note.

Error: `404 Not Found` if note doesn't exist.

---

### Delete Note
**DELETE** `/api/notes/{id}`

Deletes a note.

Response: `200 OK` on successful deletion.

Error: `404 Not Found` if note doesn't exist.

---

### Get Word Statistics
**GET** `/api/notes/{id}/stats`

Returns word frequency statistics for the note's text, sorted by count (descending).

Example:
- Text: "note is just a note"
- Response:
```json
{
  "note": 2,
  "is": 1,
  "just": 1,
  "a": 1
}
```

**Note:** Punctuation is removed, words are case-insensitive, hyphens are preserved (e.g., "state-of-the-art").

Error: `404 Not Found` if note doesn't exist.

---

## Testing

Run tests locally (requires Maven and running Docker Desktop):

```bash
mvn test
```

**Test coverage:** 20 integration tests covering all API endpoints, validation rules, pagination, filtering, and edge cases.

Tests use Testcontainers to spin up MongoDB automatically.

---

## Technology Stack

- Java 17
- Spring Boot 3.5.5
- Spring Data MongoDB
- MongoDB 7.0
- Docker & Docker Compose
- JUnit 5 & Testcontainers

---

## Project Structure

```
src/
├── main/
│   └── java/org/elsveys/
│       ├── controller/     # REST controllers
│       ├── service/        # Business logic
│       ├── repository/     # MongoDB repositories
│       ├── entity/         # Domain models
│       ├── dto/            # Data transfer objects
│       ├── mapper/         # Entity-DTO mappers
│       ├── enums/          # Tag enum
│       └── exception/      # Custom exceptions & handlers
└── test/
    └── java/org/elsveys/
        └── controller/     # Integration tests
```

---

## Notes

- MongoDB data persists in a Docker volume named `mongodb_data`
- Application runs on port 8081 (mapped from container's 8080)
- MongoDB runs on port 27017
- All timestamps are in ISO-8601 format