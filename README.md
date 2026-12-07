# Control Financiero Personal — MVP (Equipo 3)

Proyecto de Desarrollo de Software — Ingeniería de Sistemas — UAM — 2026-3

API REST para que una persona registre sus ingresos y gastos en cinco categorías
fijas, defina un presupuesto mensual y por categoría, reciba alertas con sugerencia
al llegar al 70 %, 80 % y 90 % y consulte un Dashboard. **Versión final: v1.0.0.**
El MVP se entrega como backend; la interfaz gráfica quedó fuera por acuerdo con la
stakeholder ([ADR-001](docs/adr/ADR-001-api-rest-sin-frontend.md)).

## Enlaces

| Qué | Dónde |
|---|---|
| Jira | https://equipo3pds-uam.atlassian.net/jira/software/projects/CFP/boards/1/backlog |
| Release notes v1.0.0 | [docs/release-notes-v1.0.0.md](docs/release-notes-v1.0.0.md) |
| Diapositivas de la sustentación | [enlace] |
| Video de la demo (respaldo) | [enlace] |
| Colección de Postman | [docs/postman/CFP-Demo-MVP.postman_collection.json](docs/postman/CFP-Demo-MVP.postman_collection.json) |

## Equipo y roles (tercer corte)

| Rol | Integrante |
|---|---|
| Producto | Luis Eduardo García Vázquez |
| Backend | Yahir Alfredo Hernández Flórez |
| Datos | Luis Fernando Salazar Grillo |
| Calidad | Santiago Triana Carvajal |
| Integración | Martín Pardo Aguilar |

## Funcionalidad de la v1.0.0

| Sprint | Historia | Endpoint |
|---|---|---|
| 1 | Registrar y listar gastos (RF-03 a RF-05) | `POST /api/gastos`, `GET /api/gastos`, `GET /api/categorias` |
| 2 | Presupuesto mensual y alertas 70/80/90 % (RF-07 a RF-09) | `POST /api/presupuestos`, `GET /api/presupuestos/alertas` |
| 3 | CFP-9 Registro de usuario (RF-01) | `POST /api/usuarios`, `GET /api/usuarios/me` |
| 3 | CFP-13 Ingresos (RF-02) | `POST /api/ingresos`, `GET /api/ingresos` |
| 3 | CFP-14 Movimientos por fechas (RF-11) | `GET /api/movimientos` |
| 3 | CFP-39 Límite por categoría (RF-07, RF-08) | `POST /api/presupuestos/categorias`, `GET /api/presupuestos/categorias` |
| 3 | CFP-18 Alerta por categoría al 70 % (RF-10) | incluida en `GET /api/presupuestos/alertas` |
| 3 | CFP-19, 20 y 21 Dashboard por rango (RF-12 a RF-14) | `GET /api/dashboard/resumen`, `GET /api/dashboard/categorias` |

## Cómo ejecutar

**Requisitos:** Java 21, Maven 3.9+, MySQL 8.4 (o 8.0.19+), Postman (opcional).

1. **Base de datos.** En MySQL Workbench, ejecutar en este orden:
   ```
   db/reset.sql
   db/schema.sql
   db/migraciones/V2__presupuesto_y_alertas.sql
   db/migraciones/V2_1__alerta_por_categoria.sql
   db/migraciones/V2_2__detalle_alerta_categoria.sql
   db/migraciones/V3__ingresos_y_vistas.sql
   ```
   Resultado: base `cfp_dev` con 7 tablas y 4 vistas.
2. **Backend** (usa el usuario `root` de MySQL en `localhost:3306`):
   ```powershell
   cd backend
   $env:DB_PASSWORD="<contraseña de root de MySQL>"
   mvn spring-boot:run
   ```
   La API queda en `http://localhost:8080`. Crea dos usuarios de prueba:
   `a@ejemplo.invalid` y `b@ejemplo.invalid`, contraseña `password`.
3. **Datos de demostración (opcional):** con el backend corriendo, ejecutar `db/datos_semilla.sql`.
4. **Probar:** importar la colección de Postman y ejecutar las carpetas en orden.
5. **Pruebas automatizadas:** `mvn test` (29 pruebas, base H2 en memoria).

## Documentación (paquete de entrega)

| Documento | Contenido |
|---|---|
| [Arquitectura C4](docs/arquitectura.md) | Contexto (nivel 1) y contenedores (nivel 2) |
| [Decisiones (ADR)](docs/adr/) | ADR-001 a ADR-007 |
| [Contrato OpenAPI](docs/openapi.yaml) | Todos los endpoints de la v1.0.0 |
| [Contrato del Sprint 3](docs/contrato-sprint3.md) | Ejemplos de solicitud y respuesta |
| [Modelo de datos](docs/modelo-datos.md) y [diagrama ER](docs/diagrama-er.png) | Tablas, vistas y restricciones |
| [Trazabilidad](docs/trazabilidad.md) | RF → RN → CA → código → prueba |
| [Criterios de aceptación](docs/criterios-aceptacion-sprint3.md) | CA-21 a CA-25 |
| [Matrices de pruebas](docs/matriz-pruebas-sprint3.md) | CP-01 a CP-40 y [evidencias](docs/evidencias/) |
| [Métricas de cierre](docs/metricas-cierre.md) | Planeado vs. entregado |
| [Lecciones aprendidas](docs/lecciones-aprendidas.md) | Postmortem sin culpables |
| [Backlog pendiente](docs/backlog-pendiente.md) | Qué sigue, priorizado |
| [Flujo de trabajo](docs/flujo-trabajo.md) | Ramas, commits y PR |

## Estructura del repositorio

```
backend/   API REST en Spring Boot (Java 21)
db/        esquema, migraciones, pruebas SQL, datos semilla y consultas
docs/      entregables por rol, contratos, arquitectura, ADR y evidencias
```

## Cómo trabajamos

`main` ← `develop` ← `feature/CFP-XX-descripcion`. Todo entra por PR con una
aprobación y el CI en verde ("Compilar y probar backend"). Cada sprint cerró con un PR
develop → main y una etiqueta: v0.1.0, v0.2.0 y v1.0.0.
