# Feature Specification: Enviar y recibir mensajes de texto

**Feature Branch**: `enviar-recibir-mensajes`  
**Created**: 2026-03-31
**Status**: Draft
**Input**: User description: "vamos a especificar la funcionalidad \"enviar y recibir mensajes de texto\":
El usuario puede enviar un mensaje de texto de hasta 64.000 caracteres, que se almacenará en el sistema.
El mensaje se almacenará cifrado, en forma de archivo en la ruta de almacenamiento del sistema.
El sistema producirá un enlace a la misma app, en el que se contiene la llave para la identificación y descifrado del mensaje y con esta URL podrá acceder al mensaje.
Antes de acceder al mensaje, se informará al destinatario que una vez obtenido el mensaje, este se destruirá de forma automática y ya no podrá accederse.
Tras aceptar, se desencryptará y mostrará el mensaje y se destruirá la copia del servidor.
Este proceso permite al destinatario cancelar el acceso, para preparase para el mensaje (abrir el enlace en otro disponsitivo, etc.)"

## Clarifications

### Session 2026-03-31

- Q1: Autenticación del remitente/destinatario → A: C — Ninguna autenticación; el acceso se controla únicamente mediante el `AccessLink` (uso único).
- Q2: Caducidad del enlace → B — Solo uso único, sin expiración por tiempo; el enlace permanece válido indefinidamente hasta que se consuma.
- Q3: Confirmación de consumo → B — Consumido solo tras confirmación (ACK) del cliente; requiere handshake breve para confirmar entrega antes de destruir la copia en servidor.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Envío de mensaje (Priority: P1)

Un usuario (remitente) crea y envía un mensaje de texto de hasta 64.000 caracteres que será guardado cifrado y accesible mediante un enlace único.

**Why this priority**: Es la función núcleo; sin ella no hay valor.

**Independent Test**: Desde la UI o API crear un mensaje de 64k caracteres, recibir un enlace, verificar que la petición para leer sin aceptar muestra la advertencia y, tras aceptar, leer el mensaje y comprobar que lecturas posteriores fallan.

**Acceptance Scenarios**:

1. **Given**: El remitente ha abierto el formulario de envío, **When**: introduce un texto <= 64.000 caracteres y confirma envío, **Then**: el sistema devuelve un enlace de acceso y guarda el mensaje cifrado como archivo en la ruta de almacenamiento del sistema.
2. **Given**: El remitente intenta enviar > 64.000 caracteres, **When**: confirma envío, **Then**: el sistema rechaza con mensaje de validación.
3. **Given**: El remitente usa la interfaz web, **When**: cambia entre tema claro y oscuro mediante el switch visible en la esquina superior derecha, **Then**: la preferencia se conserva en `localStorage` y la pantalla actualiza logo, acentos y estilo sin perder el texto escrito.

---

### User Story 2 - Recepción y visualización única (Priority: P1)

El destinatario abre el enlace, ve la advertencia sobre destrucción tras lectura, puede cancelar para prepararse, o aceptar para ver el mensaje; tras la aceptación y lectura, el mensaje se destruye en el servidor y enlaces posteriores no permiten acceso.

**Why this priority**: Garantiza el comportamiento de acceso único y privacidad del remitente.

**Independent Test**: Abrir el enlace, verificar advertencia, cancelar (no se consume), volver a abrir y aceptar, leer mensaje, luego intentar reabrir y comprobar que falla.

**Acceptance Scenarios**:

1. **Given**: El destinatario accede al enlace, **When**: no ha dado su consentimiento, **Then**: se muestra advertencia y opción `Cancelar` / `Aceptar`.
2. **Given**: El destinatario presiona `Cancelar`, **When**: regresa más tarde y todavía no ha aceptado, **Then**: el mensaje sigue disponible y no consumido.
3. **Given**: El destinatario presiona `Aceptar`, **When**: el sistema desencripta y muestra el mensaje, **Then**: el archivo cifrado se elimina en el servidor y accesos posteriores devuelven error (no existe).

---

### User Story 3 - Remitente verifica estado (Priority: P2)

El remitente puede consultar si el mensaje fue leído o sigue pendiente.

**Why this priority**: Permite trazabilidad básica y mejora UX; es secundaria al envío/lectura.

**Independent Test**: Enviar mensaje, abrir link sin aceptar, comprobar estado `pendiente`; aceptar y comprobar estado `leído` o `consumido`.

**Acceptance Scenarios**:

1. **Given**: Mensaje enviado, **When**: remitente consulta estado, **Then**: obtiene `pendiente` hasta que el destinatario acepte y lo lea.

---

### Edge Cases

- Enlace reproducido (replay): asegurar que solo el primer acceso que complete `prepare + ack` consume el mensaje; accesos posteriores fallan.
- Intento de acceso con llave incorrecta o manipulada: debe fallar y no revelar datos ni confirmar la existencia del mensaje.
- Fallo durante destrucción: el sistema debe reportar estado de error y exponer reintento operativo controlado.
- Interrupción de cliente tras aceptación: si el cliente cae después de la aceptación pero antes del ACK, el mensaje no se consume y puede reintentarse.
- Mensajes parcialmente corruptos en almacenamiento: detectar y reportar fallos sin exponer contenido.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST permitir que un remitente cree un mensaje de texto de hasta 64.000 caracteres y solicite su envío.
- **FR-002**: El sistema MUST validar y rechazar mensajes que excedan 64.000 caracteres.
- **FR-003**: Al enviar, el mensaje MUST almacenarse cifrado como un archivo en la ruta de almacenamiento del sistema.
- **FR-004**: El sistema MUST generar un `AccessLink` único que contenga la referencia al mensaje y la información necesaria para identificarlo y descifrarlo desde la app.
- **FR-005**: Al acceder al `AccessLink`, el destinatario MUST recibir una advertencia clara indicando que, tras aceptar, el mensaje será destruido automáticamente y no podrá volver a accederse.
- **FR-006**: El destinatario MUST poder `Cancelar` el acceso sin consumir el mensaje.
- **FR-007**: Si el destinatario `Acepta`, el sistema MUST entregar el material cifrado necesario para que la app muestre el mensaje y, tras el ACK válido, destruir la copia almacenada en el servidor.
- **FR-008**: Tras una lectura consumidora exitosa, cualquier intento posterior de acceder al enlace MUST fallar con error de recurso no disponible.
- **FR-009**: El remitente MUST poder consultar el estado del mensaje mediante un identificador seguro independiente del `AccessLink`.
- **FR-010**: Todas las operaciones que afecten a la confidencialidad MUST registrarse en auditoría mínima sin guardar el contenido en claro.
- **FR-011**: El sistema MUST manejar fallos de eliminación con compensación: si destrucción falla, marcar estado `error` y exponer acción operativa para reintento manual.

*Marcas de claridad/seguridad*

- **FR-012**: No se requiere autenticación; el acceso se controla únicamente mediante el `AccessLink` (uso único).
- **FR-013**: El `AccessLink` es de uso único y no expira por tiempo; permanece válido indefinidamente hasta consumo.
- **FR-014**: El mensaje se considera `consumido` solo tras confirmación (ACK) del cliente que valide la entrega; si el ACK no se recibe, el mensaje permanece `pendiente` y se podrá reintentar.
- **FR-015**: La interfaz web MUST ofrecer dos temas visuales, `claro` y `oscuro`, con un switch siempre visible en la esquina superior derecha que incluya iconos de sol y luna.
- **FR-016**: La preferencia de tema MUST persistirse en `localStorage` del navegador y restaurarse al volver a abrir la app.
- **FR-017**: La pantalla principal del remitente MUST mostrar únicamente una composición centrada con el logo dependiente del tema, la caja de texto del mensaje y el botón `Enviar`.
- **FR-018**: El tema claro MUST usar una estética sencilla y plana con color de acento `#133450`, y el tema oscuro MUST usar una estética `neon-glow` con color de acento `#a5eff6`.
- **FR-019**: La interfaz MUST usar `webapp/resources/img/logo_clear.png` en tema claro y `webapp/resources/img/logo_dark.png` en tema oscuro, incorporando esos assets en el aspecto de los elementos principales.

### Constitutional Constraints

- La especificación debe mantenerse agnóstica de implementación en cuanto a librerías concretas, salvo las restricciones ya ratificadas por la constitución del repositorio.
- El contenido nunca debe quedar disponible en claro dentro de controladores, servicios de aplicación, persistencia o almacenamiento temporal del servidor.
- Si hay UI y API, la responsabilidad de cifrado, descifrado cliente, advertencia, destrucción y replay debe quedar trazada entre frontend y backend.

### Key Entities

- **Mensaje**: representa el intercambio lógico; atributos principales: longitud, estado, fecha de creación, fecha de consumo, identificador público y token de consulta de remitente.
- **ArchivoCifrado**: fichero físico almacenado bajo `./contents/YYYY/MM/DD`; contiene el sobre cifrado y metadatos técnicos de integridad.
- **AccessLink**: URL de un solo uso con localizador de acceso y material de descifrado del lado cliente.
- **SesionEntrega**: reserva temporal creada al aceptar el mensaje para coordinar `prepare` y `ack` sin consumos duplicados.
- **EventoAuditoria**: registro de envío, acceso, cancelación, entrega, ACK, destrucción y errores.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Usuarios pueden enviar mensajes de hasta 64.000 caracteres sin pérdida de contenido en el 100% de los casos de validación automatizada.
- **SC-002**: Tras un `ACK` válido, intentos subsecuentes de acceso devuelven `404` o equivalente en el 100% de las pruebas de integración.
- **SC-003**: El flujo de `Cancelar` permite salir sin consumir el mensaje y reabrir el enlace sin cambios en el 100% de las pruebas manuales o E2E.
- **SC-004**: El estado del mensaje aparece correctamente (`pendiente`, `consumido`, `error`) dentro de 30 segundos en el 95% de las ejecuciones.
- **SC-005**: En pruebas de fallo de eliminación forzadas, el sistema marca `error` y registra el evento de auditoría en 100% de los escenarios.
- **SC-006**: El cambio de tema se refleja visualmente y persiste entre recargas en el 100% de las pruebas automatizadas de interfaz.

## Assumptions

- La infraestructura de almacenamiento permite crear y borrar archivos bajo `./contents`.
- La llave de descifrado se mantiene fuera de logs y persistencia del servidor.
- El remitente puede ser anónimo; el estado se consultará con un token independiente entregado al crear el mensaje.
- El servidor requiere confirmación (ACK) del cliente para marcar un mensaje como `consumido`; si no se recibe ACK, el mensaje permanece `pendiente`.

## Out of Scope

- Integración con SMS, correo o canales externos.
- Multiuso del mismo enlace o caducidad configurable en esta iteración.
- Almacenamiento de contenido descifrado en servidor, logs o base de datos.

<!-- END SPEC -->
