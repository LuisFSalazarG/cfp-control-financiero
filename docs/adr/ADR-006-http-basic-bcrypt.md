# ADR-006 — Autenticación HTTP Basic con contraseñas BCrypt

- **Estado:** Aceptada · Sprints 1 y 3
- **Contexto:** el MVP necesitaba que cada usuario viera solo sus datos, con la menor complejidad posible.
- **Decisión:** Spring Security con HTTP Basic. Las contraseñas se guardan cifradas con BCrypt y nunca se devuelven. Solo `POST /api/usuarios` es público.
- **Criterio (interesados):** el usuario necesita privacidad (solo ve sus datos) y contraseñas protegidas; HTTP Basic era lo más simple de implementar y probar en el tiempo del MVP; la mejora a tokens queda documentada para la siguiente versión.
- **Consecuencias:** todas las consultas filtran por el usuario autenticado (RNF-03). En producción debe usarse HTTPS; un esquema con tokens (JWT) queda en el backlog.
