# ADR-003 — MySQL con migraciones SQL versionadas y `ddl-auto=validate`

- **Estado:** Aceptada · Sprint 1 (ampliada en Sprints 2 y 3)
- **Contexto:** varias personas trabajan sobre la misma base. Si Hibernate creara las tablas, cada uno tendría una base distinta y las reglas no quedarían en la base.
- **Decisión:** el rol de Datos escribe el esquema y las migraciones a mano (`schema.sql`, `V2`, `V2_1`, `V2_2`, `V3`), en un orden fijo. En MySQL la API usa `ddl-auto=validate`: solo comprueba que las entidades coincidan con las tablas.
- **Criterio (interesados):** para el equipo, una sola definición de la base evita diferencias entre computadores; para el usuario, las reglas en la base protegen sus datos; para quien continúe el proyecto, los scripts versionados documentan cómo se construyó la base.
- **Consecuencias:** si falta una migración, la API no arranca y el error se ve de inmediato. Las migraciones se ejecutan manualmente; usar Flyway queda en el backlog.
