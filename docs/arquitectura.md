# Arquitectura — modelo C4 (niveles 1 y 2)

## Nivel 1 — Contexto del sistema

```mermaid
flowchart TB
    U["👤 Usuario<br/>Persona que controla sus finanzas personales"]
    S["Sistema de Control Financiero Personal<br/>API REST: ingresos, gastos, presupuestos,<br/>alertas y Dashboard"]
    F["Frontend futuro / Postman<br/>(cliente HTTP; fuera del MVP)"]
    U -- "Usa la API a través de" --> F
    F -- "Envía solicitudes HTTPS/JSON<br/>con autenticación HTTP Basic" --> S
```

- **Usuario:** una persona que registra ingresos y gastos y quiere saber cuánto lleva
  gastado frente a su presupuesto.
- **Sistema:** expone la API REST. No depende de sistemas externos (sin bancos, sin
  correo, sin servicios de terceros).
- **Cliente:** en el MVP se usa Postman; el frontend quedó fuera por acuerdo con la
  stakeholder.

## Nivel 2 — Contenedores

```mermaid
flowchart LR
    C["Cliente HTTP<br/>Postman / frontend futuro"]
    subgraph SIS["Sistema de Control Financiero Personal"]
        A["API REST<br/>Spring Boot 3.3.5 · Java 21<br/>Controladores, servicios, repositorios<br/>Seguridad HTTP Basic + BCrypt"]
        D[("Base de datos<br/>MySQL 8.4<br/>7 tablas + 4 vistas")]
    end
    G["GitHub Actions<br/>CI: compila y ejecuta las pruebas<br/>en cada PR (H2)"]
    C -- "JSON sobre HTTP :8080" --> A
    A -- "JPA / JDBC" --> D
    G -. "valida cada PR" .-> A
```

| Contenedor | Tecnología | Responsabilidad |
|---|---|---|
| API REST | Spring Boot 3.3.5, Java 21, Spring Security, JPA | Validar reglas de negocio, autenticar, exponer los endpoints |
| Base de datos | MySQL 8.4 | Guardar usuarios, gastos, ingresos, presupuestos y alertas; garantizar reglas con restricciones; calcular movimientos y Dashboard con vistas |
| CI | GitHub Actions | Compilar y ejecutar las 29 pruebas automatizadas en cada PR |

## Capas dentro de la API

```
controller/   recibe la solicitud HTTP y responde (UsuarioController, IngresoController, ...)
service/      reglas de negocio (GastoService, PresupuestoService, ConsultaAlertasCategoria)
domain/       entidades JPA (Usuario, Gasto, Presupuesto, PresupuestoCategoria, Alerta)
repository/   acceso a datos (JPA y consultas SQL sobre las vistas)
security/     HTTP Basic y BCrypt
exception/    manejo de errores 400, 401, 403, 404, 409 y 422
```

Modelo de datos: [modelo-datos.md](modelo-datos.md) y [diagrama-er.png](diagrama-er.png).
Decisiones: [adr/](adr/).
