# Guía para la Ejecución de Pruebas Manuales (Calidad)

## 1. Preparación del entorno y usuarios de prueba

1. **Base de datos:** Ejecutar los scripts en MySQL Workbench en este orden: `db/reset.sql` → `db/schema.sql` → `db/migraciones/V2__presupuesto_y_alertas.sql`.
2. **Backend:** Arrancar el servidor localmente en el puerto `8080`.
3. **Usuarios de prueba:** El sistema identifica al usuario automáticamente mediante la sesión:
   - **Usuario A:** `a@ejemplo.invalid`
   - **Usuario B:** `b@ejemplo.invalid`

**Nota:** Reemplazar `<CONTRASEÑA>` por la contraseña del usuario de prueba al ejecutar los comandos. No publicar credenciales reales en el repositorio.

---

## 2. Flujo de pruebas del Sprint 2 (CP-13 a CP-23)

Ejecutar los pasos en el orden indicado para validar el funcionamiento del presupuesto mensual y las alertas.

### Paso 1: Definir el gasto mensual (`POST /api/presupuestos`)

El mes y el año los asigna el sistema automáticamente con la fecha actual.

**CP-13: Definir gasto mensual válido**

Resultado esperado: `201 Created` con `mes`, `anio` y `montoLimite`.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/presupuestos \
  -H "Content-Type: application/json" \
  -d '{"monto": 1000000}'
```

**CP-14: Gasto mensual en 0**

Resultado esperado: `400 Bad Request` y no se guarda el presupuesto.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/presupuestos \
  -H "Content-Type: application/json" \
  -d '{"monto": 0}'
```

### Paso 2: Registrar gastos (`POST /api/gastos`)

Registrar los montos acumulados para evaluar los porcentajes y los umbrales de alertas.

**CP-15: Gasto de $400.000 sobre presupuesto de $1.000.000**

Resultado esperado: `porcentajeGastado = 40`.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 400000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba porcentaje 40%"}'
```

**CP-18: Gasto adicional de $200.000**

Acumulado: $600.000, equivalente al 60 %.

Resultado esperado: `alertasActivas` vacía.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 200000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba sin alerta 60%"}'
```

**CP-16: Gasto adicional de $100.000**

Acumulado: $700.000, equivalente al 70 %.

Resultado esperado: Se genera una alerta de nivel 70 con una sugerencia.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 100000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba alerta 70%"}'
```

**CP-19: Gasto adicional de $30.000**

Acumulado: $730.000, equivalente al 73 %.

Resultado esperado: No se genera nuevamente la alerta del 70 %.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 30000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba no repeticion 73%"}'
```

**CP-17: Gastos adicionales hasta el 80 % y 90 %**

Resultado esperado: Se genera una alerta al alcanzar el 80 % y otra al alcanzar el 90 %.

Registrar gasto adicional de $70.000:

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 70000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba alerta 80%"}'
```

Registrar gasto adicional de $100.000:

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 100000, "categoriaId": 1, "fecha": "2026-11-12", "nota": "Prueba alerta 90%"}'
```

### Paso 3: Consultar presupuesto y alertas (`GET /api/presupuestos/alertas`)

El usuario se obtiene automáticamente de la sesión.

Verificar los siguientes aspectos:

- `porcentajeGastado`.
- `alertasActivas`.
- Que cada alerta incluya una sugerencia (CP-21).
- Que no existan alertas duplicadas para el mismo nivel y mes.

**Consultar estado y alertas del Usuario A**

Resultado esperado: `200 OK`.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X GET http://localhost:8080/api/presupuestos/alertas \
  -H "Content-Type: application/json"
```

---

## 3. Pruebas de Seguridad, Privacidad y Regresión

### 3.1. Seguridad: Consultar sin iniciar sesión (CP-22)

Verificar que no se permita consultar las alertas sin autenticación.

Resultado esperado: `401 Unauthorized`.

```bash
curl -i -X GET http://localhost:8080/api/presupuestos/alertas \
  -H "Content-Type: application/json"
```

### 3.2. Privacidad: Aislamiento de datos entre usuarios (CP-23 - RNF-03)

El Usuario B consulta `/api/presupuestos/alertas` con sus propias credenciales.

Resultado esperado: El Usuario B solo debe visualizar su información, nunca las alertas ni los presupuestos del Usuario A.

```bash
curl -i -u 'b@ejemplo.invalid:<CONTRASEÑA>' -X GET http://localhost:8080/api/presupuestos/alertas \
  -H "Content-Type: application/json"
```

### 3.3. Regresión del Sprint 1 (CP-24)

Confirmar que los casos críticos del Sprint 1 siguen funcionando con el mismo resultado esperado.

**CP-11: Consultar categorías**

Resultado esperado: `200 OK` con las cinco categorías.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X GET http://localhost:8080/api/categorias
```

**CP-02: Registrar gasto con monto en 0**

Resultado esperado: `400 Bad Request`.

```bash
curl -i -u 'a@ejemplo.invalid:<CONTRASEÑA>' -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 0, "categoriaId": 1, "fecha": "2026-11-12"}'
```

---

## 4. Registro de evidencias

Cada caso de prueba ejecutado debe documentarse utilizando la plantilla `docs/plantilla-evidencia.md`.

Registrar:

- Identificador del caso de prueba.
- Requisito o criterio de aceptación.
- Fecha de ejecución.
- Responsable de la prueba.
- Datos de entrada.


---

## 4. Flujo de pruebas del Sprint 3 — Cierre MVP (CP-25 a CP-40)

### 4.1 Usuarios (`POST /api/usuarios` y `GET /api/usuarios/me`)
```bash
# CP-25: Registrar usuario válido (Público, sin -u) -> Esperado: 201 Created sin contrasenaHash
curl -i -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombreCompleto": "Ana Pérez", "correo": "ana@example.com", "cedula": "1000000001", "telefono": "3001234567", "contrasena": "UnaClaveSegura1!"}'

# CP-26: Registro inválido (sin teléfono) -> Esperado: 400 Bad Request
curl -i -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombreCompleto": "Sin Tel", "correo": "sintel@example.com", "cedula": "1000000002", "contrasena": "UnaClaveSegura1!"}'

# CP-27: Registro duplicado (mismo correo o cédula) -> Esperado: 409 Conflict
curl -i -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombreCompleto": "Ana Pérez", "correo": "ana@example.com", "cedula": "1000000001", "telefono": "3001234567", "contrasena": "UnaClaveSegura1!"}'

# CP-28: Consultar datos propios -> Esperado: 200 OK
curl -i -u ana@example.com:UnaClaveSegura1! -X GET http://localhost:8080/api/usuarios/me
- Resultado esperado.
- Resultado obtenido.
- Estado: PASÓ / FALLÓ.
- Captura de pantalla correspondiente.

Los resultados deberán utilizarse como evidencia del proceso de Calidad e Integración del Sprint 2.

# CP-29: Registrar ingreso válido -> Esperado: 201 Created
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/ingresos \
  -H "Content-Type: application/json" \
  -d '{"monto": 1500000, "fecha": "2026-11-26", "nota": "Pago de nómina"}'

# CP-30: Registrar ingreso inválido (monto en 0) -> Esperado: 400 Bad Request
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/ingresos \
  -H "Content-Type: application/json" \
  -d '{"monto": 0, "fecha": "2026-11-26", "nota": "Ingreso inválido"}'


# CP-31: Consultar movimientos en rango válido -> Esperado: 200 OK con INGRESO/GASTO y totales
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X GET "http://localhost:8080/api/movimientos?desde=2026-11-01&hasta=2026-11-30"

# CP-32: Consultar movimientos con rango inválido (desde > hasta) -> Esperado: 400 Bad Request
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X GET "http://localhost:8080/api/movimientos?desde=2026-11-30&hasta=2026-11-01"


# CP-33: Resumen de ingresos, egresos y diferencia -> Esperado: 200 OK
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X GET "http://localhost:8080/api/dashboard/resumen?desde=2026-11-01&hasta=2026-11-30"

# CP-34: Distribución por categorías (monto y porcentaje) -> Esperado: 200 OK (0.0 si no hay egresos)
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X GET "http://localhost:8080/api/dashboard/categorias?desde=2026-11-01&hasta=2026-11-30"


# CP-35: Definir presupuesto válido para categoría -> Esperado: 201 Created
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/presupuestos/categorias \
  -H "Content-Type: application/json" \
  -d '{"categoria": "ENTRETENIMIENTO", "montoLimite": 200000}'

# CP-36a: Categoría inexistente -> Esperado: 422 Unprocessable Entity
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/presupuestos/categorias \
  -H "Content-Type: application/json" \
  -d '{"categoria": "INEXISTENTE", "montoLimite": 200000}'

# CP-36b: Monto límite en 0 -> Esperado: 400 Bad Request
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/presupuestos/categorias \
  -H "Content-Type: application/json" \
  -d '{"categoria": "ENTRETENIMIENTO", "montoLimite": 0}'

# CP-37: Alcanzar 70% ($140.000) y validar alerta en GET /api/presupuestos/alertas (sin duplicar)
curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X POST http://localhost:8080/api/gastos \
  -H "Content-Type: application/json" \
  -d '{"monto": 140000, "categoriaId": 4, "fecha": "2026-11-26", "nota": "Cine y salidas"}'

curl -i -u a@ejemplo.invalid:<CONTRASEÑA> -X GET http://localhost:8080/api/presupuestos/alertas


# CP-38: Acceso sin credenciales -> Esperado: 401 Unauthorized
curl -i -X GET http://localhost:8080/api/usuarios/me
curl -i -X GET "http://localhost:8080/api/movimientos?desde=2026-11-01&hasta=2026-11-30"
curl -i -X GET "http://localhost:8080/api/dashboard/resumen?desde=2026-11-01&hasta=2026-11-30"

# CP-39: Aislamiento entre usuarios (Usuario B solo ve sus datos) -> Esperado: 200 OK sin datos de A
curl -i -u b@ejemplo.invalid:<CONTRASEÑA> -X GET http://localhost:8080/api/ingresos
curl -i -u b@ejemplo.invalid:<CONTRASEÑA> -X GET "http://localhost:8080/api/movimientos?desde=2026-11-01&hasta=2026-11-30"
curl -i -u b@ejemplo.invalid:<CONTRASEÑA> -X GET http://localhost:8080/api/presupuestos/categorias
