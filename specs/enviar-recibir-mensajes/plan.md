# Implementation Plan: Enviar y recibir mensajes de texto

**Branch**: `enviar-recibir-mensajes` | **Date**: 2026-03-31 | **Spec**: `specs/enviar-recibir-mensajes/spec.md`
**Input**: Feature specification from `specs/enviar-recibir-mensajes/spec.md`

## Summary

Construir un flujo de mensajería efímera de un solo uso con backend Spring Boot y frontend Vue/Vite. El texto entra por HTTP, se cifra en el borde del backend antes de llegar al controlador, se guarda como archivo bajo `./contents/YYYY/MM/DD`, y el destinatario solo descifra en el navegador usando material incluido en el enlace de acceso. El borrado definitivo sucede únicamente tras un `ACK` válido del cliente.

## Technical Context

**Language/Version**: Java 25 para backend; TypeScript 5 + Vue 3 para frontend; Node.js 22 LTS para toolchain Vite.  
**Primary Dependencies**: Spring Boot 4.0.5, Spring Web MVC, Spring Data JPA, H2, BouncyCastle, Vue 3, Vite, Tailwind CSS, Vitest, Cypress.  
**Storage**: H2 para metadatos/estado/auditoría y sistema de ficheros para sobres cifrados bajo `./contents/YYYY/MM/DD`.  
**Testing**: JUnit Jupiter + Spring test slices + integration tests; Vitest + Vue Test Utils; Cypress para E2E.  
**Target Platform**: Navegadores modernos desktop/mobile para la UI y JVM server single-instance en Windows/Linux.  
**Project Type**: Web application con SPA frontend y API backend.  
**Performance Goals**: Crear mensaje + generar enlace en < 2 s p95 para 64 KB; mostrar advertencia de acceso en < 500 ms p95; completar `ACK + destrucción` en < 1 s p95 local/dev.  
**Constraints**: El contenido en claro no puede cruzar el borde del controlador ni almacenarse en servidor; decryption solo en cliente; acceso de un solo uso; tema claro/oscuro persistido en `localStorage`; UI centrada de una sola pantalla; directorios de contenido particionados por fecha.  
**Scale/Scope**: MVP monoinstancia, cientos de mensajes diarios, un destinatario por mensaje y un remitente sin autenticación.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- `Stack compliance`: PASS. El plan usa Vue.js + Vite + Tailwind CSS en `webapp/` y Java 25 + Spring Boot 4.x + JPA + BouncyCastle en backend.
- `Architecture compliance`: PASS. Se planifica separar dominio, casos de uso, puertos y adaptadores; HTTP, cifrado, JPA y filesystem permanecen fuera del dominio.
- `TDD compliance`: PASS. La implementación se desglosará empezando por pruebas fallidas en backend (dominio, adapters e integración) y frontend (Vitest/E2E).
- `Security lifecycle compliance`: PASS. Se cubren cifrado en borde, descifrado solo en cliente, acceso único, replay, ACK y destrucción.
- `Branch hygiene`: PARTIAL. El trabajo ya está en una rama dedicada (`enviar-recibir-mensajes`), pero la rama todavía debe publicarse al remoto antes de implementar para cumplir la constitución por completo.

## Project Structure

### Documentation (this feature)

```text
specs/enviar-recibir-mensajes/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── message-access.openapi.yaml
└── tasks.md
```

### Source Code (repository root)

```text
pom.xml
src/
├── main/
│   ├── java/com/indenova/esigna/cyberblink/
│   │   ├── application/
│   │   │   └── message/
│   │   ├── domain/
│   │   │   └── message/
│   │   ├── adapters/
│   │   │   ├── inbound/http/
│   │   │   ├── outbound/persistence/
│   │   │   ├── outbound/storage/
│   │   │   └── outbound/crypto/
│   │   └── config/
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/indenova/esigna/cyberblink/

webapp/
├── package.json
├── vite.config.ts
├── src/
│   ├── app/
│   ├── components/
│   ├── features/messages/
│   ├── services/
│   └── styles/
└── resources/
    └── img/
        ├── logo_clear.png
        └── logo_dark.png
```

**Structure Decision**: Mantener el backend Spring Boot en la raíz actual y convertir `webapp/` en la SPA Vite/Vue/Tailwind para aprovechar los logos ya presentes. En backend se aplicará empaquetado hexagonal dentro de `src/main/java/com/indenova/esigna/cyberblink/`.

**TDD Evidence Plan**: Primero pruebas de dominio para estados y políticas de consumo; después pruebas de adaptadores para path sharding, cifrado streaming y ACK/destrucción; luego pruebas de controlador/filtro con Spring; después pruebas Vitest para envío, tema y advertencia; por último Cypress para flujo end-to-end de enviar, abrir, cancelar, aceptar, ACK y reintento bloqueado.

## Phase 0 Research Summary

- Usar `webapp/` como app Vite/Vue/Tailwind y mantener backend actual evita una migración innecesaria del módulo Maven.
- El material de descifrado debe viajar en el fragmento de URL (`#k=...`) para que no vuelva al servidor en la navegación posterior, aunque el backend siga emitiendo la URL completa en la respuesta.
- El contenido se cifra en un adaptador de borde (filtro + request wrapper streaming) antes de tocar controladores o casos de uso; el backend solo persiste sobres cifrados y hashes/verificadores.
- El remitente obtiene un `statusUrl` independiente del `AccessLink` para consultar estado sin autenticación.

## Phase 1 Design Summary

- `data-model.md` define `MessageRecord`, `CipherContentFile`, `DeliverySession` y `AuditEvent`.
- `contracts/message-access.openapi.yaml` documenta el API HTTP para creación, consulta de advertencia, preparación de entrega, ACK y consulta de estado.
- `quickstart.md` describe arranque local de backend y frontend, tests y estructura de `./contents`.

## Post-Design Constitution Check

- `Stack compliance`: PASS.
- `Architecture compliance`: PASS.
- `TDD compliance`: PASS.
- `Security lifecycle compliance`: PASS.
- `Branch hygiene`: PARTIAL hasta publicar la rama dedicada en el remoto.

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Rama local aún no publicada | El remoto se configuró después de crear la rama y aún falta `push -u` | No hay forma de cumplir completamente la higiene de rama sin publicar la rama antes de implementar |
