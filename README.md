# DevConnect – Developer and Project Management API

## Project Overview

DevConnect is a Spring Boot REST API application that manages developers and projects. It provides APIs to create, retrieve, search, and update developer and project information.

The application uses DTOs to separate API request and response data from database entities.

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- REST APIs
- Postman

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/
├── dto/
│   ├── developer/
│   └── project/
├── model/
├── repository/
├── service/
└── service/impl/
```

## Database Configuration

The application uses PostgreSQL.

Create a PostgreSQL database named `devconnectc` and configure your database credentials using environment variables.

The database password is read through `DB_PASSWORD`.

For Windows PowerShell:

```powershell
$env:DB_PASSWORD="YOUR_DATABASE_PASSWORD"
```

Do not commit actual database credentials to GitHub.

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/garg-manasveni/DevConnect.git
```

2. Open the project directory:

```bash
cd DevConnect
```

3. Set the database password in your terminal:

```powershell
$env:DB_PASSWORD="YOUR_DATABASE_PASSWORD"
```

4. Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8080`

## API Endpoints

### Developer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | Get all developers |
| GET | `/api/v1/developers/{id}` | Get developer by ID |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |
| PUT | `/api/v1/developers/{id}` | Replace developer details |
| PATCH | `/api/v1/developers/{id}` | Partially update developer details |

### Project APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | Get all projects |
| GET | `/api/v1/projects/{id}` | Get project by ID |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developer/{developerId}` | Get projects associated with a developer |
| PUT | `/api/v1/projects/{id}` | Replace project details |
| PATCH | `/api/v1/projects/{id}` | Partially update project details |

## Main Request Fields

### Developer

- name
- phoneNumber
- email
- bio
- city
- skills
- linkedInURL
- githubInURL
- yearsOfExperience

### Project

- projectTitle
- projectDescription
- skills
- ownerId
- techStack
- gitHubUrl
- memberIds

## Update Behaviour

- PUT replaces the resource using the supplied update request.
- PATCH updates only the fields supplied with non-null values.
- An omitted or null field is left unchanged in PATCH requests.
- An empty collection can be supplied to clear the corresponding collection.
- Invalid or unknown resource IDs return appropriate error responses.

## Testing

The APIs were tested using Postman.

Testing covered:

- Creating and retrieving developers.
- Listing all developers.
- Searching developers by skill.
- Updating developers using PUT and PATCH.
- Duplicate email and phone number validation.
- Creating and retrieving projects.
- Searching projects by skill.
- Retrieving projects associated with a developer.
- Updating projects using PUT and PATCH.
- Project membership updates.
- Handling unknown developer and project IDs.

Automated tests were executed using:

```powershell
.\mvnw.cmd clean test
```

Result: BUILD SUCCESS.

## Repository

GitHub: https://github.com/garg-manasveni/DevConnect