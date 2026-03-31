# Quickstart: Enviar y recibir mensajes de texto

## 1. Prerrequisito de gobernanza

La rama dedicada `enviar-recibir-mensajes` ya existe y está publicada en el remoto, por lo que el prerrequisito de gobernanza ya está cumplido.

## 2. Backend Spring Boot

- Mantener el módulo Maven actual.
- Añadir la configuración de almacenamiento base `./contents` y asegurar la creación automática de subcarpetas `YYYY/MM/DD`.
- Añadir BouncyCastle al backend si todavía no está presente en `pom.xml`.
- Asegurar que el proyecto usa `spring-boot-starter-test` y `spring-boot-starter-webmvc-test` para los slices MVC de Spring Boot 4.

### Backend test strategy

- JUnit Jupiter para reglas de dominio y casos de uso.
- `@DataJpaTest` para persistencia de `MessageRecord`, `DeliverySession` y `AuditEvent`.
- `@WebMvcTest` o integración completa para filtros, controllers y flujo `prepare + ack`.
- La verificación final debe cubrir `prepare + ack`, recuperación de destrucción fallida y reintentos del enlace de acceso sin expiración temporal.

## 3. Frontend Vue/Vite/Tailwind

- Inicializar `webapp/` con npm + Vite + Vue + TypeScript.
- Incorporar Tailwind y definir variables de tema para:
  - claro: estilo sencillo y plano con acento `#133450`
  - oscuro: estilo `neon-glow` con acento `#a5eff6`
- Mantener el switch de tema visible en esquina superior derecha con iconos de sol y luna.
- Usar `webapp/resources/img/logo_clear.png` y `webapp/resources/img/logo_dark.png` según el tema activo.

### Frontend test strategy

- Vitest para:
  - validación del textarea (límite 64.000)
  - persistencia y restauración del tema
  - renderizado del flujo de advertencia/aceptación
- Cypress para:
  - enviar un mensaje
  - abrir el enlace
  - cancelar sin consumir
  - aceptar, descifrar en cliente, enviar ACK
  - verificar que un segundo acceso falla

## 4. Flujo funcional esperado

1. El remitente escribe un mensaje centrado en pantalla y pulsa `Enviar`.
2. El backend cifra en el borde, guarda el archivo y devuelve `accessUrl` + `statusUrl`.
3. El destinatario abre el `accessUrl`, ve la advertencia y decide `Cancelar` o `Aceptar`.
4. Si acepta, la app cliente solicita `prepare`, recibe el sobre cifrado, descifra localmente y muestra el mensaje.
5. La app envía `ACK`; el backend borra el archivo y marca el mensaje como `CONSUMED`.
6. El remitente puede revisar el estado con el `statusUrl` mientras el mensaje siga pendiente o ya consumido.
7. Si el borrado falla temporalmente, el backend permite reintentar la destrucción sin exponer el contenido en claro.

## 5. Directorios de contenido

Ejemplo de ruta final:

```text
./contents/2026/03/31/0d5d0d6f-6b53-4c4b-87e5-2a8b726f5e71.bin
```

## 6. Comandos de referencia

```powershell
./mvnw test
```

```powershell
./mvnw.cmd -Dtest=PrepareAndAckMessageFlowTest,RetryFailedDestructionFlowTest,AccessLinkNonExpiryTest test
```

```powershell
cd webapp
npm install
npm run test
npm run dev
```
