# Guion de demo — Sprint 3

**Duración sugerida:** 8–10 minutos  
**Alcance:** APIs backend; no se presenta frontend.

## 1. Contexto y alcance — 1 minuto

Explicar que el Sprint 3 cierra el MVP backend. La stakeholder confirmó que
este incremento se entrega como API REST, por lo que no se incluyen gráficas
ni interfaz.

Historias demostradas: CFP-9, CFP-13, CFP-14, CFP-18, CFP-19, CFP-20, CFP-21
y CFP-39.

## 2. Registro de usuario — 1 minuto

1. Ejecutar `POST /api/usuarios` con datos válidos.
2. Mostrar `201 Created`.
3. Confirmar que la respuesta no contiene `contrasenaHash`.
4. Repetir el correo y mostrar `409 Conflict`.

## 3. Ingreso y movimientos — 2 minutos

1. Autenticarse con el usuario creado.
2. Ejecutar `POST /api/ingresos`.
3. Registrar un gasto de prueba.
4. Consultar `GET /api/movimientos` con un rango que incluya ambos.
5. Cambiar el rango y comprobar que los movimientos fuera del intervalo no
   aparecen.

## 4. Presupuesto y alerta por categoría — 2 minutos

1. Crear un límite de $200.000 para Entretenimiento.
2. Registrar gastos hasta acumular $120.000 y consultar el porcentaje.
3. Registrar $20.000 adicionales.
4. Consultar `/api/presupuestos/alertas`.
5. Mostrar el nivel 70 y la sugerencia.
6. Consultar de nuevo y comprobar que no se duplica la alerta.

## 5. APIs del Dashboard — 2 minutos

1. Ejecutar `/api/dashboard/resumen` y mostrar ingresos, egresos y diferencia.
2. Ejecutar `/api/dashboard/categorias` y mostrar monto y porcentaje.
3. Cambiar el rango y verificar que los totales cambian de forma consistente.
4. Comparar un total de la respuesta con la suma manual de los movimientos.

## 6. Seguridad y cierre — 1–2 minutos

1. Consultar un endpoint protegido sin credenciales y mostrar `401`.
2. Autenticarse con otro usuario y confirmar que no ve los movimientos del
   primero.
3. Recordar que QA ejecutará los casos CP-25 a CP-40.
4. Mostrar el enlace de Jira y los PR asociados.

## Checklist de la demo

- [ ] API de registro responde `201`.
- [ ] No se expone la contraseña.
- [ ] Ingreso y gasto aparecen en movimientos.
- [ ] El filtro de fechas es inclusivo.
- [ ] Presupuesto por categoría calcula porcentaje.
- [ ] Alerta de 70 % incluye sugerencia y no se repite.
- [ ] Resumen del Dashboard cuadra manualmente.
- [ ] Categorías muestran monto y porcentaje.
- [ ] `401` sin autenticación.
- [ ] Aislamiento entre usuarios.
