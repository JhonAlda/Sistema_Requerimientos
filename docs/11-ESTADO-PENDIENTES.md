# Estado y Pendientes

## Implementado

- Proyecto Maven con Java 21.
- Spring Boot, JPA, Security, Validation y REST.
- Entidades principales.
- Repositorios JPA.
- DTO y controladores REST.
- Login y logout por sesión.
- BCrypt.
- Roles y autorización.
- CRUD de catálogos principales.
- Requerimientos y despachos parciales.
- Inventario transaccional.
- Dashboard y reportes básicos.
- Frontend HTML/CSS/JavaScript.
- SQL Server configurado.
- Configuración de respuestas API uniforme.
- Protección CSRF de sesión y autorización por rol/área.
- Pruebas unitarias de validación, despachos, áreas y último administrador.
- CRUD frontend de usuarios, áreas, almacenes, productos y asignaciones.
- Perfil de sesión con nombre, rol, usuario, ID e inicio de sesión.
- Accesos finales por rol.
- Auditoría de movimientos de stock por almacén.
- Registro automático de operaciones exitosas y pantalla de consulta de auditoría.
- Consultas mejoradas con filtros, resumen y exportación CSV.
- Pruebas MockMvc de token CSRF y respuestas de autenticación.
- Matriz de auditoría funcional actualizada en [[12-matriz-auditoria]].
- Puerto configurado actualmente en `8087`.
- El contexto de Spring arranca y conecta con SQL Server en la suite de pruebas.

## Pendiente o incompleto

- Completar filtros por fecha, área, almacén y producto en reportes.
- Mejorar historial de requerimientos y despachos.
- Agregar exportación PDF y Excel.
- Agregar auditoría real en acciones sensibles.
- Ampliar pruebas de integración/HTTP y automatización de navegador.
- Agregar cancelación de requerimientos y despachos.
- Separar credenciales reales de `application.properties`.
- Configurar perfiles `dev` y `prod`.
- Definir migraciones controladas antes de producción (Flyway no está habilitado actualmente).
- Restringir CORS al dominio de despliegue y servir con HTTPS.
- Definir y persistir nombre de empresa y responsable real del área.

## Riesgo conocido

`ddl-auto=update` es útil durante desarrollo, pero no reemplaza una estrategia de migración controlada en producción.

## Próxima prioridad

1. Validar los CRUDs y asignaciones desde navegador.
2. Ejecutar pruebas completas de requerimientos, despachos e inventario.
3. Completar cancelación de requerimientos y despachos si el negocio lo requiere.
4. Preparar perfiles de ejecución y migraciones controladas.
5. Agregar exportación PDF/Excel si se requiere fuera de CSV.
