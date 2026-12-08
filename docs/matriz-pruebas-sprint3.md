# Matriz de Pruebas — Sprint 3 (Cierre MVP)

**Proyecto:** Control Financiero Personal — MVP  
**Responsable:** Santiago Triana Carvajal (Calidad)  
**Historia:** CFP-37  
**Alcance:** Validación funcional, seguridad y regresión de la API REST del Sprint 3 (CA-21 a CA-25).

| Caso | Criterio / RF | Qué se prueba | Datos de Entrada | Resultado Esperado |
|---|---|---|---|---|
| **CP-25** | CA-21 / RF-01 | Registrar usuario válido | `POST /api/usuarios` con nombre, correo, cédula, teléfono y contraseña válidos | `201 Created` con datos públicos del usuario; sin exponer `contrasenaHash` |
| **CP-26** | CA-21 / RF-01 | Registro con datos faltantes o inválidos | `POST /api/usuarios` sin teléfono o con correo inválido | `400 Bad Request` y no se crea el usuario |
| **CP-27** | CA-21 / RF-01 | Registro con correo o cédula duplicados | `POST /api/usuarios` con un correo o cédula ya existentes | `409 Conflict` y no se duplican datos |
| **CP-28** | CA-21 / CA-10 | Consultar datos del usuario autenticado | `GET /api/usuarios/me` con credenciales válidas | `200 OK` con los datos públicos del usuario de la sesión |
| **CP-29** | CA-22 / RF-02 | Registrar ingreso válido | `POST /api/ingresos` con `monto: 1500000`, `fecha: "2026-11-26"` y nota | `201 Created` con `id`, `tipo: "INGRESO"`, `monto`, `fecha`, `nota` y `fechaRegistro` |
| **CP-30** | CA-22 / RF-02 | Registrar ingreso con monto o fecha inválidos | `POST /api/ingresos` con `monto: 0` o fecha inválida | `400 Bad Request` y no se registra el ingreso |
| **CP-31** | CA-23 / RF-11 | Consultar movimientos por rango válido | `GET /api/movimientos?desde=2026-11-01&hasta=2026-11-30` | `200 OK` con ingresos y gastos del usuario en el rango, `totalIngresos`, `totalEgresos` y `diferencia` |
| **CP-32** | CA-23 / RF-11 | Consultar movimientos con rango inválido | `GET /api/movimientos?desde=2026-11-30&hasta=2026-11-01` (`desde` > `hasta`) | `400 Bad Request` con mensaje de rango inválido |
| **CP-33** | CA-24 / RF-12 | Consultar resumen del Dashboard por rango | `GET /api/dashboard/resumen?desde=2026-11-01&hasta=2026-11-30` | `200 OK` con `ingresos`, `egresos` y `diferencia` exactos |
| **CP-34** | CA-24 / RF-13 | Consultar distribución por categorías en Dashboard | `GET /api/dashboard/categorias?desde=2026-11-01&hasta=2026-11-30` | `200 OK` con `monto` y `porcentaje` exacto por categoría (o `0.0` si no hay egresos, sin `NaN`) |
| **CP-35** | CA-25 / RF-07 | Definir presupuesto por categoría válido | `POST /api/presupuestos/categorias` con `categoria: "ENTRETENIMIENTO"` y `montoLimite: 200000` | `201 Created` con `mes`, `anio`, `montoLimite`, `gastado` y `porcentajeGastado` |
| **CP-36** | CA-25 / RF-07 | Presupuesto con categoría inexistente o monto inválido | `POST /api/presupuestos/categorias` con categoría inválida (`422`) o `montoLimite: 0` (`400`) | `422 Unprocessable Entity` o `400 Bad Request` según corresponda |
| **CP-37** | CA-25 / RF-10 | Alerta por categoría al alcanzar 70 % y no repetición | Gasto acumulado de $140.000 sobre límite de $200.000 (70 %) y otro gasto adicional en el mismo nivel | `GET /api/presupuestos/alertas` incluye alerta de la categoría con `nivel: 70` y sugerencia, sin duplicarse |
| **CP-38** | Seguridad | Acceso sin autenticación a endpoints protegidos | `GET /api/usuarios/me`, `GET /api/movimientos` y `GET /api/dashboard/resumen` sin credenciales | `401 Unauthorized` en todos los endpoints protegidos |
| **CP-39** | Privacidad | Aislamiento de datos entre usuarios distintos | Usuario B consulta `GET /api/ingresos`, `GET /api/movimientos` y `GET /api/presupuestos/categorias` | `200 OK` mostrando únicamente los registros propios del Usuario B, nunca los del Usuario A |
| **CP-40** | Regresión | Funcionamiento continuo de Sprints 1 y 2 | Ejecución de casos críticos de gastos (`POST /api/gastos`), presupuesto general y alertas (`CP-01` a `CP-24`) | Mismos resultados esperados que en los Sprints 1 y 2 |
