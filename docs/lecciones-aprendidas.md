# Postmortem y lecciones aprendidas (sin culpables)

Se analizan procesos y decisiones, no personas. Partimos de que cada uno hizo lo
mejor que pudo con lo que sabía y tenía en ese momento.

## Qué salió bien

- Las dailies en Jira mostraron el estado real y los bloqueos se dijeron a tiempo.
- Cada sprint terminó con una versión en `main` y el CI bloqueó PR con pruebas rotas.
- Las reglas críticas quedaron también en la base de datos (ADR-004).

## Lección 1 — La integración se concentró al final del sprint

**5 porqués**
1. ¿Por qué los 7 PR del Sprint 3 se unieron el 06/12, dos días antes del cierre? Porque estuvieron abiertos entre 2 y 11 días (los primeros se abrieron el 25/11).
2. ¿Por qué tanto tiempo abiertos? Porque cada PR esperaba a otro (el #20 y el #22 dependían del #18; el #23, del #17) y nadie tenía el turno de unir.
3. ¿Por qué nadie unía? Porque unir dependía de una sola persona y no había un plazo acordado.
4. ¿Por qué no había plazo? Porque la definición de terminado decía "PR aprobado", no "PR unido a develop".
- **Causa raíz:** el proceso no definía cuándo ni quién une un PR aprobado.
- **Acción para el próximo proyecto:** un PR aprobado y en verde se une en menos de 24 horas; cualquier integrante puede hacerlo siguiendo el orden de dependencias publicado en la planning.

## Lección 2 — El modelo de datos cambió después de empezar a programar

**5 porqués**
1. ¿Por qué hubo que rehacer migraciones (tabla `alerta`, `gasto_fijo`)? Porque no coincidían con las entidades o con el alcance final.
2. ¿Por qué no coincidían? Porque Datos y Backend diseñaron en paralelo desde el contrato.
3. ¿Por qué el contrato no bastó? Porque no listaba los campos exactos de cada tabla ni lo que quedaba fuera del sprint.
- **Causa raíz:** el modelo no se validó contra el contrato y las entidades al inicio del sprint.
- **Acción:** revisión cruzada contrato ↔ modelo ↔ entidades en la planning, antes de abrir ramas.

## Lección 3 (opcional) — El CI no probaba con la misma base que producción

- **Hecho:** el CI usa H2; un PR podía pasar el CI y fallar en MySQL si faltaba una migración.
- **Acción:** migraciones con Flyway y pruebas con MySQL en el CI (Testcontainers).

## Resumen para la diapositiva

| Lección aprendida | Acción para el próximo proyecto |
|---|---|
| Integrar al final concentra el riesgo en los últimos días | PR aprobado se une en menos de 24 h, en un orden de dependencias acordado en la planning |
| Diseñar datos y código en paralelo sin revisión cruzada genera retrabajo | Revisión contrato ↔ modelo ↔ entidades en la planning |
