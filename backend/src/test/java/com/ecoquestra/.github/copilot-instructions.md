# EcoQuestra backend rules

EcoQuestra is a college project for Chennai only. Citizens report pollution
with a live-camera photo, GPS, pin and description. Authority teams are
alerted, start work, and upload an after photo. Resolved reports leave the
map after 24 hours but stay in History.

Stack: Java 21, Spring Boot 3, Maven, Spring Security + JWT (BCrypt),
Spring Data JPA, PostgreSQL + PostGIS, Flyway, WebSocket (STOMP),
springdoc-openapi, Lombok, JUnit 5 + Mockito.
Base package: com.ecoquestra. Modules: auth, user, report, media, team,
alert, priority, history, area, realtime, common.
Each module has controller, service, repository, dto, entity.

Rules:
- Controllers call services only, never repositories.
- Use DTOs for requests and responses; never return entities.
- Constructor injection (Lombok @RequiredArgsConstructor).
- Bean Validation on inputs. One global @RestControllerAdvice with a
  consistent JSON error body.
- Secrets come from environment variables, never hard-coded.
- Roles: CITIZEN, AUTHORITY, ADMIN. Enforce ownership in services.
- Status flow: REPORTED -> ASSIGNED -> IN_PROGRESS -> RESOLVED
  (REJECTED as a side branch). Every status change writes a row to
  report_events.
- Coordinates must be inside Chennai (lat 12.8 to 13.3, lng 80.0 to 80.35).
  The pin must be within 100 m of the GPS point.
- A citizen cannot delete a report after IN_PROGRESS, and cannot replace
  its photo.
- Only blurred images are public; originals are private.
- Priority levels: CRITICAL, MODERATE, LOW.
- Alert source: AI_AUTO or MANUAL.
- Generate complete, compilable code with imports. Do not invent libraries,
  versions or methods. Keep comments short. 
where to save this in any folder or file in our porject?