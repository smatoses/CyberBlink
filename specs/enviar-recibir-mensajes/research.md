# Research: Enviar y recibir mensajes de texto

## Decision 1: Usar `webapp/` como frontend Vite + Vue + Tailwind

- **Decision**: Convertir la carpeta existente `webapp/` en la SPA de frontend con Vite, Vue 3 y Tailwind CSS.
- **Rationale**: Ya contiene los logos de ambos temas en `webapp/resources/img/`, lo que evita mover activos y permite que la UI arranque sobre una estructura ya alineada con el diseño solicitado.
- **Alternatives considered**:
  - `frontend/` separado: válido por la constitución, pero obligaba a duplicar o reubicar assets sin un beneficio claro para este MVP.
  - Plantillas Thymeleaf dentro de Spring: rechazado porque el usuario pidió explícitamente npm + Vite + Vue.js.

## Decision 2: Mantener el backend Maven actual y aplicar hexagonal architecture dentro de `src/main/java`

- **Decision**: Mantener el backend en el módulo Spring Boot ya existente y reorganizar paquetes internos en `domain`, `application`, `adapters` y `config`.
- **Rationale**: El `pom.xml` ya cumple Java 25, Spring Boot 4.x, JPA y H2. La evolución más barata y coherente es introducir puertos y adaptadores dentro del módulo actual.
- **Alternatives considered**:
  - Crear módulo `backend/` aparte: aumentaba trabajo de build y de empaquetado sin aportar valor inmediato.
  - Dejar la app sin separación hexagonal: rechazado por incumplir la constitución.

## Decision 3: Almacenar solo metadatos en H2 y sobres cifrados en filesystem shardeado por fecha

- **Decision**: Guardar metadatos, estados y auditoría en H2; guardar el contenido cifrado como archivo bajo `./contents/YYYY/MM/DD/<messageId>.bin`.
- **Rationale**: Responde al requisito explícito de almacenamiento en archivos y evita acumulación en una sola carpeta. H2 queda reservado para búsquedas de estado y replay control.
- **Alternatives considered**:
  - Guardar blobs cifrados en H2: rechazado porque contradice el requisito de ruta de almacenamiento en filesystem.
  - Guardar todo solo en filesystem: rechazado porque complica consultas de estado, auditoría y locks de entrega.

## Decision 4: Cifrado en el borde del backend mediante filtro streaming y descifrado solo en cliente

- **Decision**: Introducir un adaptador HTTP de borde (filtro/request wrapper) que procese el cuerpo entrante como stream y lo transforme en sobre cifrado antes de que llegue al controlador; el backend nunca expondrá plaintext a dominio ni controladores. El descifrado del mensaje se hará exclusivamente en el navegador.
- **Rationale**: Alinea el diseño con la restricción más importante del usuario: el servidor no debe trabajar con el contenido descifrado ni siquiera temporalmente dentro de la lógica de aplicación.
- **Alternatives considered**:
  - Cifrado en controlador/servicio: rechazado porque el contenido en claro ya habría cruzado los límites de aplicación.
  - Descifrado en backend al leer: rechazado por la regla de que el servidor nunca tenga el contenido descifrado.

## Decision 5: Incluir la llave de descifrado en el fragmento del `AccessLink`

- **Decision**: El `AccessLink` público tendrá un localizador de acceso en la ruta y la llave/semilla de descifrado en el fragmento de URL (`#k=`), que el navegador puede leer pero no reenvía al servidor por navegación estándar.
- **Rationale**: Cumple la exigencia de que la URL contenga el material para identificación/descifrado y reduce el riesgo de que la llave termine en logs o en la persistencia del servidor.
- **Alternatives considered**:
  - Query parameter tradicional: rechazado porque es más fácil que aparezca en logs de acceso, proxies o historiales del servidor.
  - Guardar la llave en servidor y devolver solo un token: rechazado porque trasladaba el descifrado al servidor o implicaba custodiar material sensible innecesariamente.

## Decision 6: Flujo receptor en dos pasos con `prepare` + `ack`

- **Decision**: El flujo del destinatario será `warning -> accept/prepare -> entrega de sobre cifrado -> descifrado cliente -> ack -> destrucción`.
- **Rationale**: El ACK es obligatorio por la aclaración Q3. Separar la preparación de la destrucción evita marcar un mensaje como consumido cuando el cliente se cae antes de recibir o mostrar el contenido.
- **Alternatives considered**:
  - Consumir al pulsar `Aceptar`: rechazado por la aclaración Q3.
  - Borrar antes del ACK y confiar en retry manual: rechazado por inconsistencia con el comportamiento acordado.

## Decision 7: Estado del remitente mediante `statusUrl` independiente

- **Decision**: La respuesta de creación devolverá un `statusUrl` con un token opaco para consultar el estado del mensaje sin autenticación.
- **Rationale**: El remitente no se autentica, pero la historia de usuario P2 exige observabilidad del estado. Un token opaco evita exponer el `AccessLink` del destinatario.
- **Alternatives considered**:
  - Reusar el `AccessLink`: rechazado porque mezcla capacidades de lectura y consulta.
  - No ofrecer estado al remitente: rechazado porque incumple FR-009.

## Decision 8: Temas via `data-theme` + `localStorage`

- **Decision**: Implementar tema claro/oscuro con un switch siempre visible en la esquina superior derecha, iconos sol/luna, variables CSS/Tailwind y persistencia en `localStorage`.
- **Rationale**: Satisface el requerimiento visual con un mecanismo simple, testable y desacoplado del backend.
- **Alternatives considered**:
  - Persistir tema en backend: rechazado por complejidad innecesaria en un sistema sin autenticación.
  - Un único tema fijo: rechazado porque incumple el requisito de UX.
