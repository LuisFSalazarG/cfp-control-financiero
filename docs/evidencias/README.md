# Evidencias de Pruebas de Calidad — Sprint 3 (CP-25 a CP-40)

- **Ejecutado por:** Santiago (Rol: Quality Assurance)
- **Fecha de ejecución:** 2026-12-07
- **Rama evaluada:** `develop` (commit `d0b9234`)
- **Entorno:** Windows + MySQL 8 (`cfp_dev` con esquema V1–V3) + Spring Boot (`localhost:8080`)
- **Herramienta:** Postman Collection Runner (`CFP-QA-Sprint3.postman_collection.json`)

## Resumen de Ejecución Global
- **Peticiones ejecutadas:** 37
- **Verificaciones (Assertions):** [52] passed / 0 failed (100% PASS)
- **Resumen visual:** Ver `EVIDENCIA 1 a EVIDENCIA 8`
- **Exportación cruda:** Ver `resultados-cp25-cp40.json`

## Índice de Capturas por Caso de Prueba (CP-25 a CP-40)

| Caso | Descripción | Resultado | Archivo de Evidencia |
|---|---|---|---|
| **CP-25** | Registrar usuario válido (HTTP 201, sin exponer contraseña) | PASS | `captura-cp25.png` |
| **CP-26** | Registro inválido: sin teléfono / correo inválido (HTTP 400) | PASS | `captura-cp26.png` |
| **CP-27** | Registro con correo duplicado (HTTP 409) | PASS | `captura-cp27.png` |
| **CP-28** | Consultar perfil `/api/usuarios/me` autenticado (HTTP 200) | PASS | `captura-cp28.png` |
| **CP-29** | Registrar ingreso válido (HTTP 201) | PASS | `captura-cp29.png` |
| **CP-30** | Registrar ingreso inválido: monto 0 / fecha inválida (HTTP 400) | PASS | `captura-cp30.png` |
| **CP-31** | Consultar movimientos por rango con totales (HTTP 200) | PASS | `captura-cp31.png` |
| **CP-32** | Consultar movimientos con rango invertido / solo `desde` (HTTP 400) | PASS | `captura-cp32.png` |
| **CP-33** | Resumen del Dashboard financiero (HTTP 200) | PASS | `captura-cp33.png` |
| **CP-34** | Distribución y porcentajes por categoría en Dashboard (HTTP 200) | PASS | `captura-cp34.jpg` |
| **CP-35** | Configurar límite de presupuesto por categoría (HTTP 201) | PASS | `captura-cp35.png` |
| **CP-36** | Límite inválido: categoría inexistente / monto en 0 (HTTP 422) | PASS | `captura-cp36.png` |
| **CP-37** | Generación de alerta preventiva nivel 70 con sugerencia (HTTP 200/201) | PASS | `captura-cp37.png` |
| **CP-38** | Acceso a endpoints protegidos sin credenciales (HTTP 401) | PASS | `captura-cp38.png` |
| **CP-39** | Aislamiento entre usuarios: usuario B sin datos de usuario A (HTTP 200) | PASS | `captura-cp39.png` |
| **CP-40** | Prueba de regresión sobre flujos de gastos y presupuestos Sprint 1–2 | PASS | `captura-cp40.png` |

## Observaciones de Calidad
- **Aislamiento de sesión en pruebas:** Se ajustó la colección de Postman para deshabilitar la persistencia automática de cookies entre peticiones, garantizando la validación real del código `HTTP 401` en `CP-38`.
- **Formato numérico COP:** En `CP-35`, verificar representación de `montoLimite` (observado en PR #26 de Backend para serializar como entero sin decimales en pesos colombianos).
