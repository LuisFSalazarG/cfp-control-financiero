# ADR-002 — Spring Boot 3 con Java 21 para la API

- **Estado:** Aceptada · Sprint 1
- **Contexto:** el equipo necesitaba un framework conocido, con validación, seguridad y acceso a datos integrados.
- **Decisión:** Spring Boot 3.3.5 sobre Java 21, con Spring Web, Spring Security, Spring Data JPA y Bean Validation. Maven para compilar.
- **Criterio (interesados):** el equipo ya conocía Java y Spring (menor riesgo); Spring trae seguridad y validación probadas, que protegen los datos del usuario; es estándar en la industria, lo que facilita que otro equipo lo mantenga.
- **Consecuencias:** estructura en capas (controller, service, domain, repository). Pruebas con MockMvc y H2 en el perfil `test`.
