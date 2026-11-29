# Contrato REST — Sprint 3

**Proyecto:** Control Financiero Personal — MVP
**Sprint:** EQUIPO-03 · Sprint 3 · Cierre MVP
**Versión del contrato:** 0.3.0
**Alcance:** backend, sin frontend.

## Convenciones

- Base URL local: `http://localhost:8080`.
- JSON con codificación UTF-8.
- Fechas: `AAAA-MM-DD`.
- Valores monetarios: enteros en pesos colombianos (COP), mayores que cero.
- Los endpoints protegidos requieren autenticación HTTP Basic.
- El endpoint de registro de usuario es público; los demás endpoints `/api/**`
  requieren autenticación.
- `401` significa que falta autenticación o las credenciales no son válidas.
- `400` significa que la entrada no cumple las reglas de validación.
- `409` significa conflicto por un correo o cédula ya registrados.
- `422` se reserva para una categoría o referencia semánticamente inválida.
- Las consultas siempre filtran por el usuario autenticado.
- En los endpoints con `desde` y `hasta`, el rango es inclusivo. Ambos valores
  se omiten juntos para consultar el mes actual o se envían juntos para
  consultar un rango específico. Enviar solo uno de los dos responde `400`.

## 1. Usuarios — CFP-9 / RF-01

### `POST /api/usuarios`

Registra una cuenta. No requiere autenticación.

**Solicitud**

```json
{
  "nombreCompleto": "Ana Pérez",
  "correo": "ana@example.com",
  "cedula": "1000000001",
  "telefono": "3001234567",
  "contrasena": "UnaClaveSegura1!"
}
```

**Respuesta `201 Created`**

```json
{
  "id": 3,
  "nombreCompleto": "Ana Pérez",
  "correo": "ana@example.com",
  "cedula": "1000000001",
  "telefono": "3001234567"
}
```

La respuesta nunca incluye la contraseña ni `contrasenaHash`.

### `GET /api/usuarios/me`

Devuelve los datos públicos del usuario autenticado. No existe un listado
general de usuarios.

**Respuesta `200 OK`**

```json
{
  "id": 3,
  "nombreCompleto": "Ana Pérez",
  "correo": "ana@example.com",
  "cedula": "1000000001",
  "telefono": "3001234567"
}
```

## 2. Ingresos — CFP-13 / RF-02

### `POST /api/ingresos`

Registra un ingreso del usuario autenticado.

**Solicitud**

```json
{
  "monto": 1500000,
  "fecha": "2026-11-26",
  "nota": "Pago de nómina"
}
```

**Respuesta `201 Created`**

```json
{
  "id": 10,
  "tipo": "INGRESO",
  "monto": 1500000,
  "fecha": "2026-11-26",
  "nota": "Pago de nómina",
  "fechaRegistro": "2026-11-26T10:15:00"
}
```

### `GET /api/ingresos?desde=AAAA-MM-DD&hasta=AAAA-MM-DD`

Devuelve los ingresos del usuario autenticado. El rango es inclusivo y, si se
omite, se usa el mes actual.

## 3. Movimientos — CFP-14 / RF-11

### `GET /api/movimientos?desde=2026-11-01&hasta=2026-11-30`

Combina ingresos y gastos del usuario autenticado.

**Respuesta `200 OK`**

```json
{
  "desde": "2026-11-01",
  "hasta": "2026-11-30",
  "movimientos": [
    {
      "id": 10,
      "tipo": "INGRESO",
      "monto": 1500000,
      "fecha": "2026-11-26",
      "categoria": null,
      "nota": "Pago de nómina"
    },
    {
      "id": 21,
      "tipo": "GASTO",
      "monto": 50000,
      "fecha": "2026-11-26",
      "categoria": "ALIMENTACION",
      "nota": "Mercado"
    }
  ],
  "totalIngresos": 1500000,
  "totalEgresos": 50000,
  "diferencia": 1450000
}
```

## 4. Presupuesto por categoría — CFP-39 / RF-07 y RF-08

### `POST /api/presupuestos/categorias`

Define o actualiza el límite de una categoría para el mes actual.

**Solicitud**

```json
{
  "categoria": "ENTRETENIMIENTO",
  "montoLimite": 200000
}
```

**Respuesta `201 Created`**

```json
{
  "categoria": "ENTRETENIMIENTO",
  "mes": 11,
  "anio": 2026,
  "montoLimite": 200000,
  "gastado": 120000,
  "porcentajeGastado": 60.0
}
```

### `GET /api/presupuestos/categorias`

Devuelve los límites y el porcentaje actual de cada categoría del usuario.

## 5. Alertas — CFP-18 / RF-10

### `GET /api/presupuestos/alertas`

Mantiene la respuesta general del Sprint 2 y agrega el estado por categoría.

**Respuesta `200 OK`**

```json
{
  "porcentajeGastado": 70.0,
  "alertasActivas": [
    {
      "nivel": 70,
      "porcentajeGastado": 70.0,
      "categoria": "ENTRETENIMIENTO",
      "mes": 11,
      "anio": 2026,
      "mensaje": "Has alcanzado el 70% del límite de Entretenimiento.",
      "sugerencia": "Revisa tus gastos de entretenimiento para no superar el límite.",
      "fechaCreacion": "2026-11-26T10:20:00"
    }
  ],
  "categorias": [
    {
      "categoria": "ENTRETENIMIENTO",
      "montoLimite": 200000,
      "gastado": 140000,
      "porcentajeGastado": 70.0,
      "alertaNivel": 70
    }
  ]
}
```

La alerta se crea al alcanzar o superar el 70 %, incluye sugerencia y no se
duplica para la misma categoría, nivel y mes.

## 6. Dashboard como API — CFP-19, CFP-20 y CFP-21

No se construye interfaz gráfica en este sprint.

### `GET /api/dashboard/resumen?desde=2026-11-01&hasta=2026-11-30`

**Respuesta `200 OK`**

```json
{
  "desde": "2026-11-01",
  "hasta": "2026-11-30",
  "ingresos": 2000000,
  "egresos": 1200000,
  "diferencia": 800000
}
```

### `GET /api/dashboard/categorias?desde=2026-11-01&hasta=2026-11-30`

**Respuesta `200 OK`**

```json
{
  "desde": "2026-11-01",
  "hasta": "2026-11-30",
  "totalEgresos": 1000000,
  "categorias": [
    {
      "categoria": "ALIMENTACION",
      "monto": 400000,
      "porcentaje": 40.0
    }
  ]
}
```

El porcentaje es `monto / totalEgresos * 100`. Si no hay egresos, los
porcentajes deben ser `0.0`, no `NaN` ni división por cero.

## Errores comunes

```json
{
  "message": "El rango de fechas no es válido"
}
```

| Situación | Código |
|---|---:|
| Sin credenciales en endpoint protegido | 401 |
| Campo obligatorio ausente o inválido | 400 |
| Correo o cédula repetidos | 409 |
| Categoría inexistente | 422 |
| Recurso inexistente | 404 |

## Fuera del contrato del Sprint 3

- Frontend, gráficas visuales y componentes de interfaz.
- Gastos fijos mensuales (CFP-22).
- Corrección o eliminación de gastos (CFP-28).
- Conexión bancaria, inteligencia artificial, multicuenta y CRUD de categorías.
