# ADR-007 — Flujo de trabajo con Git: main, develop y ramas por historia

- **Estado:** Aceptada · Sprint 1
- **Contexto:** cinco personas trabajando en paralelo necesitaban integrar sin romper lo de los demás.
- **Decisión:** `main` ← `develop` ← `feature/CFP-XX-descripcion`. Todo entra por PR con 1 aprobación y el check de CI en verde, con *squash merge*. El ID de Jira va en la rama, el commit y el PR. Cada sprint termina con un PR develop → main y una etiqueta de versión.
- **Criterio (interesados):** para la docente y el equipo, cada cambio queda trazado de Jira al código; el CI protege a todos de integrar algo roto; las versiones por sprint permiten entregar incrementos a la stakeholder.
- **Consecuencias:** trazabilidad de Jira a código. Detalle en [flujo-trabajo.md](../flujo-trabajo.md).
