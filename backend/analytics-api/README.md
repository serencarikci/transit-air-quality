# analytics-api

Read-side REST API over TimescaleDB continuous aggregates and alert/prediction orchestration.

- OAuth2 resource server (Keycloak JWT)
- RFC 7807 errors, MapStruct DTOs, springdoc OpenAPI

```bash
mvn -f backend/pom.xml -pl analytics-api -am spring-boot:run
```
