# Data Model: Enviar y recibir mensajes de texto

## 1. MessageRecord

- **Purpose**: Entidad raíz que representa un mensaje efímero compartido por un remitente.
- **Core Fields**:
  - `id`: UUID interno.
  - `accessLocator`: token opaco público usado en el `AccessLink`.
  - `accessKeyVerifier`: hash/verificador del material de descifrado entregado al cliente.
  - `statusToken`: token opaco para consulta de estado del remitente.
  - `status`: `PENDING`, `DELIVERY_PREPARED`, `CONSUMED`, `ERROR`.
  - `characterCount`: entero entre 1 y 64000.
  - `storagePath`: ruta relativa bajo `./contents/YYYY/MM/DD`.
  - `checksum`: huella de integridad del archivo cifrado.
  - `createdAt`: timestamp de creación.
  - `preparedAt`: timestamp de preparación de entrega, opcional.
  - `consumedAt`: timestamp de consumo definitivo, opcional.
  - `errorCode`: código de error operativo, opcional.
- **Validation Rules**:
  - `characterCount` <= 64000.
  - `accessLocator` y `statusToken` deben ser únicos.
  - `storagePath` debe apuntar a la fecha derivada de `createdAt`.

## 2. CipherContentFile

- **Purpose**: Representa el sobre cifrado almacenado en filesystem.
- **Core Fields**:
  - `path`: ruta absoluta o relativa al fichero.
  - `algorithm`: identificador del sobre cifrado.
  - `ciphertextLength`: tamaño del blob cifrado.
  - `metadata`: IV, nonce, AAD y versión del formato del sobre.
- **Validation Rules**:
  - El archivo debe existir mientras `MessageRecord.status` sea `PENDING` o `DELIVERY_PREPARED`.
  - Su checksum debe coincidir con `MessageRecord.checksum`.

## 3. DeliverySession

- **Purpose**: Reserva transitoria para coordinar `prepare` y `ack` sin doble consumo.
- **Core Fields**:
  - `id`: UUID.
  - `messageId`: referencia a `MessageRecord`.
  - `ackTokenHash`: hash del token de ACK emitido al cliente.
  - `preparedAt`: timestamp de emisión.
  - `expiresAt`: timestamp corto para invalidar ACK antiguos.
  - `state`: `OPEN`, `ACKED`, `ABANDONED`, `EXPIRED`.
- **Validation Rules**:
  - Solo puede existir una sesión `OPEN` por mensaje.
  - Un `ackTokenHash` solo puede usarse una vez.

## 4. AuditEvent

- **Purpose**: Evidencia operativa y de seguridad del ciclo de vida.
- **Core Fields**:
  - `id`: UUID.
  - `messageId`: referencia opcional.
  - `eventType`: `MESSAGE_CREATED`, `WARNING_VIEWED`, `ACCESS_CANCELLED`, `DELIVERY_PREPARED`, `ACK_RECEIVED`, `CONTENT_DESTROYED`, `REPLAY_BLOCKED`, `ERROR`.
  - `occurredAt`: timestamp.
  - `details`: metadatos no sensibles.
- **Validation Rules**:
  - No almacenar plaintext ni llave completa.

## Relationships

- `MessageRecord` 1:1 `CipherContentFile`
- `MessageRecord` 1:N `AuditEvent`
- `MessageRecord` 1:0..1 `DeliverySession` abierta

## State Transitions

- `PENDING -> DELIVERY_PREPARED`: tras `prepare` válido y emisión de `ackToken`.
- `DELIVERY_PREPARED -> CONSUMED`: tras `ACK` válido y destrucción correcta del archivo.
- `DELIVERY_PREPARED -> PENDING`: si la sesión expira o no llega `ACK`.
- `PENDING -> ERROR`: fallo irrecuperable de almacenamiento, verificación o destrucción.
- `DELIVERY_PREPARED -> ERROR`: error de destrucción o inconsistencia de sesión.

## Client-Only State

- `theme`: `light` | `dark`, persistido en `localStorage` con clave `cyberblink-theme`.
- `draftMessage`: estado local del textarea, no persistido por backend.
