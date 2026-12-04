# Control Financiero Personal - MVP (Equipo 3)

Proyecto de Desarrollo de Software — Ingeniería de Sistemas — UAM — 2026-3

Sistema para que una persona registre sus ingresos y gastos en cinco categorías fijas,
defina un gasto mensual, fije gastos por categoría, consulte un Dashboard y reciba
alertas con sugerencia al llegar al 70 %, 80 % y 90 % de lo definido.

- **Jira:** https://equipo3pds-uam.atlassian.net/jira/software/projects/CFP/boards/1/backlog
- **Sprint actual:** EQUIPO-03 · Sprint 3 · Cierre MVP (24/11/2026 - 08/12/2026)
- **Alcance del sprint:** solo backend; no se construye frontend.
- **Ítems del sprint:** CFP-9, CFP-13, CFP-14, CFP-18, CFP-19, CFP-20, CFP-21 y CFP-39 (22 SP).
- **Versión objetivo:** v0.3.0

## Equipo y roles (tercer corte)

| Rol | Integrante |
|---|---|
| Producto | Luis Eduardo García Vázquez |
| Backend | Yahir Alfredo Hernández Flórez |
| Datos | Luis Fernando Salazar Grillo |
| Calidad | Santiago Triana Carvajal |
| Integración | Martín Pardo Aguilar |

## Estructura del repositorio

```
docs/      entregables por rol (contrato, modelo, matriz, producto, evidencias)
db/        scripts SQL y migraciones de la base de datos
backend/   API REST en Spring Boot (Java 21)
```

## Funcionalidad entregada en el Sprint 2

- **Gasto mensual (RF-07):** `POST /api/presupuestos` define el monto límite del mes.
- **Total y porcentaje (RF-08):** `GET /api/presupuestos/alertas` devuelve el porcentaje gastado.
- **Alertas 70/80/90 (RF-09):** alerta con sugerencia al llegar a cada nivel; no se repite en el mismo nivel y se reinicia cada mes.
- Contrato completo: [docs/contrato-presupuesto.md](docs/contrato-presupuesto.md).
- Matriz de pruebas: [docs/matriz-pruebas-sprint2.md](docs/matriz-pruebas-sprint2.md).

## Objetivo del Sprint 3

El Sprint 3 completa el MVP mediante APIs REST. Las historias del Dashboard
(CFP-19, CFP-20 y CFP-21) entregan datos y filtros en backend; las gráficas y
la interfaz quedan fuera del alcance acordado con la stakeholder.

| Historia | Entrega backend |
|---|---|
| CFP-9 / RF-01 | Registro de usuario con validaciones y contraseña cifrada |
| CFP-13 / RF-02 | Registro de ingresos |
| CFP-14 / RF-11 | Consulta de movimientos con rango de fechas |
| CFP-39 / RF-07/RF-08 | Límite y porcentaje de presupuesto por categoría |
| CFP-18 / RF-10 | Alerta por categoría al alcanzar el 70 %, con sugerencia |
| CFP-19 / RF-12 | Resumen de ingresos, egresos y diferencia |
| CFP-20 / RF-13 | Totales y peso por categoría |
| CFP-21 / RF-14 | Filtro por fechas para las consultas del Dashboard |

- Criterios de aceptación: [docs/criterios-aceptacion-sprint3.md](docs/criterios-aceptacion-sprint3.md).
- Contrato de API: [docs/contrato-sprint3.md](docs/contrato-sprint3.md).
- Guion de demo: [docs/guion-demo-sprint3.md](docs/guion-demo-sprint3.md).
- Validación funcional: [docs/validacion-producto-sprint3.md](docs/validacion-producto-sprint3.md).
- Acta de revisión: [docs/acta-revision-sprint3.md](docs/acta-revision-sprint3.md).
- **Estado:** las funcionalidades anteriores están planificadas; su implementación y pruebas corresponden a CFP-36 y CFP-37.
- **Fuera del sprint:** CFP-22 (gastos fijos) y CFP-28 (RF-15).

## Cómo ejecutar el backend

```bash
cd backend
mvn spring-boot:run     # levanta la API
mvn test                # ejecuta las pruebas
```

## Cómo trabajamos

Las reglas de ramas, commits y pull requests están en [docs/flujo-trabajo.md](docs/flujo-trabajo.md).
Resumen: `main` ← `develop` ← `feature/CFP-XX-descripcion`, y el ID de Jira va siempre
en la rama, el commit y el PR.
