# Sportsly – Backend

REST API for **Sportsly**, a social network built only for sports. It connects athletes, coaches, scouts, organizers and fans.

> **Status:** Beta, under active development.

## The problem

- Local athletes struggle to get visibility and get scouted.
- Amateurs have a hard time finding tournaments, games and like-minded groups.
- Sports discussion gets buried under unrelated content on general social networks.

Sportsly gives athletes a digital sports resume, organizers a place to host events, and fans a focused place to talk.

## Features

- **Accounts:** signup, login, password change, BCrypt hashing and JWT authentication
- **Athlete profiles:** sports, experience level, achievements and follows
- **Posts:** feed, likes, comments and `@mention` notifications
- **Tournaments:** creation, lifecycle status, applications and organizer review
- **Community:** groups and events
- **Messaging:** direct conversations over REST
- **Discovery:** search across users, tournaments and groups, plus trending tags
- **Notifications:** follows, likes, comments, mentions and tournament applications

## Tech stack

Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA (Hibernate), PostgreSQL, Gradle

## Getting started

### Prerequisites

- JDK 21
- PostgreSQL

### Setup

```bash
git clone https://github.com/Rishi895-Rathi/Sportsly-java-backend.git
cd Sportsly-java-backend
createdb sportsly
cp .env.example .env
```

Edit `.env`:

| Variable | Description |
| --- | --- |
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/sportsly` |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Random string of at least 32 characters. If empty, a temporary key is generated and tokens stop working after a restart |
| `JWT_EXPIRATION_MS` | Token lifetime (default `86400000`, 24 hours) |

### Run

```sh
./gradlew bootRun # Windows: gradlew.bat bootRun
```

The API starts at `http://localhost:8080`. Check it with `GET /api/health`.

### Authentication

Sign up or log in to receive a token, then send it on protected requests:

```http
Authorization: Bearer <token>
```

## API overview

| Base path | Purpose |
| --- | --- |
| `/api/auth` | Signup, login, username check, password change |
| `/api/users` | Profiles, suggestions, follow |
| `/api/posts` | Feed, posts, likes, comments |
| `/api/tournaments` | Tournaments and applications |
| `/api/achievements` | Athlete achievements |
| `/api/groups` | Create, join and leave groups |
| `/api/events` | List and create events |
| `/api/messages` | Conversations and messages |
| `/api/notifications` | Notifications and read status |
| `/api/search` | Global search and mention suggestions |
| `/api/tags` | Trending tags |

## Roadmap

- Automated tests for authentication and ownership rules
- Response DTOs that keep private fields out of public responses
- Input validation and consistent error handling

## License

[MIT](LICENSE)
