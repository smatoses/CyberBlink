# Tasks: Enviar y recibir mensajes de texto

**Input**: Design documents from `specs/enviar-recibir-mensajes/`
**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/message-access.openapi.yaml`, `quickstart.md`

**Tests**: Tests are REQUIRED for this feature. Backend changes use JUnit Jupiter and Spring test slices; frontend changes use Vitest; cross-story flow uses Cypress.

**Organization**: Tasks are grouped by user story so each story remains independently implementable and testable.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Prepare the repository and toolchains before feature implementation.

- [ ] T001 Verify feature-branch isolation against repository HEAD in .git/HEAD
- [ ] T002 Add backend crypto and test dependencies in pom.xml
- [ ] T003 [P] Scaffold frontend npm workspace and scripts in webapp/package.json
- [ ] T004 [P] Configure Vite and Vitest entry points in webapp/vite.config.ts
- [ ] T005 [P] Configure Cypress runner and base URL in webapp/cypress.config.ts
- [ ] T006 [P] Configure H2 and `./contents` storage properties in src/main/resources/application.properties

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Create the shared architecture and infrastructure that every story depends on.

**⚠️ CRITICAL**: No user story work should begin until this phase is complete.

- [ ] T007 [P] Add failing message lifecycle tests in src/test/java/com/indenova/esigna/cyberblink/domain/message/MessageRecordLifecycleTest.java
- [ ] T008 [P] Add failing content path sharding tests in src/test/java/com/indenova/esigna/cyberblink/adapters/outbound/storage/FileSystemCipherContentStoreTest.java
- [ ] T009 [P] Add failing encrypted edge filter tests in src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/EncryptedPayloadFilterTest.java
- [ ] T010 [P] Add failing theme persistence tests in webapp/src/app/theme/useTheme.spec.ts
- [ ] T011 Create shared domain models and ports in src/main/java/com/indenova/esigna/cyberblink/domain/message/MessageRecord.java
- [ ] T012 [P] Create JPA metadata persistence types in src/main/java/com/indenova/esigna/cyberblink/adapters/outbound/persistence/MessageRecordEntity.java
- [ ] T013 [P] Implement date-sharded filesystem storage adapter in src/main/java/com/indenova/esigna/cyberblink/adapters/outbound/storage/FileSystemCipherContentStore.java
- [ ] T014 [P] Implement BouncyCastle crypto configuration and request edge filter in src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/EncryptedPayloadFilter.java
- [ ] T015 [P] Implement centered app shell and theme switch in webapp/src/App.vue
- [ ] T016 [P] Implement theme variables and shared visual tokens in webapp/src/styles/theme.css
- [ ] T017 Implement module wiring, audit plumbing, and shared error mapping in src/main/java/com/indenova/esigna/cyberblink/config/MessageModuleConfig.java

**Checkpoint**: Hexagonal boundaries, encrypted edge handling, storage sharding, and frontend shell are ready.

---

## Phase 3: User Story 1 - Envío de mensaje (Priority: P1) 🎯 MVP

**Goal**: Let a sender submit up to 64,000 characters and receive recipient and sender links while the backend stores only encrypted content.

**Independent Test**: Submit a valid message from the Vue UI, receive `accessUrl` and `statusUrl`, and confirm the backend persists only encrypted content under `./contents/YYYY/MM/DD`.

### Tests for User Story 1

- [ ] T018 [P] [US1] Add failing contract test for `POST /api/messages` in src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/CreateMessageControllerTest.java
- [ ] T019 [P] [US1] Add failing use-case test for access and status link issuance in src/test/java/com/indenova/esigna/cyberblink/application/message/CreateMessageUseCaseTest.java
- [ ] T020 [P] [US1] Add failing sender composer UI test in webapp/src/features/messages/send/SendMessageView.spec.ts

### Implementation for User Story 1

- [ ] T021 [US1] Implement message creation use case in src/main/java/com/indenova/esigna/cyberblink/application/message/CreateMessageUseCase.java
- [ ] T022 [P] [US1] Implement `POST /api/messages` HTTP adapter in src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/CreateMessageController.java
- [ ] T023 [P] [US1] Implement sender API client for creation responses in webapp/src/services/messageApi.ts
- [ ] T024 [US1] Implement centered sender composer view with themed logos in webapp/src/features/messages/send/SendMessageView.vue
- [ ] T025 [US1] Wire sender startup route and app bootstrap in webapp/src/main.ts

**Checkpoint**: User Story 1 is functional when a sender can create a message and receive both links without plaintext leaking into backend layers.

---

## Phase 4: User Story 2 - Recepción y visualización única (Priority: P1)

**Goal**: Let the recipient inspect the warning, cancel safely, accept delivery, decrypt in the browser, send ACK, and prevent replay.

**Independent Test**: Open a valid recipient link, cancel without consuming, reopen and accept, reveal the message client-side, send ACK, then verify a second access fails.

### Tests for User Story 2

- [ ] T026 [P] [US2] Add failing contract tests for warning, prepare, and ACK endpoints in src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageAccessControllerTest.java
- [ ] T027 [P] [US2] Add failing integration test for prepare/ACK replay handling in src/test/java/com/indenova/esigna/cyberblink/integration/message/PrepareAndAckMessageFlowTest.java
- [ ] T028 [P] [US2] Add failing recipient flow UI test in webapp/src/features/messages/access/MessageAccessView.spec.ts

### Implementation for User Story 2

- [ ] T029 [US2] Implement delivery preparation use case in src/main/java/com/indenova/esigna/cyberblink/application/message/PrepareMessageDeliveryUseCase.java
- [ ] T030 [P] [US2] Implement ACK completion use case in src/main/java/com/indenova/esigna/cyberblink/application/message/AcknowledgeMessageDeliveryUseCase.java
- [ ] T031 [P] [US2] Implement warning, prepare, and ACK controller in src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageAccessController.java
- [ ] T032 [P] [US2] Implement delivery session persistence and replay guards in src/main/java/com/indenova/esigna/cyberblink/adapters/outbound/persistence/DeliverySessionEntity.java
- [ ] T033 [P] [US2] Implement client-side decrypt and ACK hook in webapp/src/features/messages/access/useMessageAccess.ts
- [ ] T034 [US2] Implement recipient warning and reveal screen in webapp/src/features/messages/access/MessageAccessView.vue

**Checkpoint**: User Story 2 is functional when recipient access is one-time, cancel is non-destructive, and replay attempts are blocked after ACK.

---

## Phase 5: User Story 3 - Remitente verifica estado (Priority: P2)

**Goal**: Let the sender check whether the message is pending, consumed, or in error via a separate sender-facing link.

**Independent Test**: Create a message, open the sender status link, observe `PENDING`, complete recipient ACK, and refresh to observe `CONSUMED` or `ERROR` on failure paths.

### Tests for User Story 3

- [ ] T035 [P] [US3] Add failing contract test for `GET /api/messages/status/{statusToken}` in src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageStatusControllerTest.java
- [ ] T036 [P] [US3] Add failing use-case test for sender status projection in src/test/java/com/indenova/esigna/cyberblink/application/message/GetMessageStatusUseCaseTest.java
- [ ] T037 [P] [US3] Add failing sender status UI test in webapp/src/features/messages/status/MessageStatusView.spec.ts

### Implementation for User Story 3

- [ ] T038 [US3] Implement sender status query use case in src/main/java/com/indenova/esigna/cyberblink/application/message/GetMessageStatusUseCase.java
- [ ] T039 [P] [US3] Implement sender status controller in src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageStatusController.java
- [ ] T040 [P] [US3] Implement sender status data hook in webapp/src/features/messages/status/useMessageStatus.ts
- [ ] T041 [US3] Implement sender status page in webapp/src/features/messages/status/MessageStatusView.vue

**Checkpoint**: User Story 3 is functional when sender status can be checked without exposing recipient access capability.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Add cross-story verification, guardrails, and documentation.

- [ ] T042 [P] Add Cypress end-to-end lifecycle coverage in webapp/cypress/e2e/message-lifecycle.cy.ts
- [ ] T043 [P] Add hexagonal and plaintext-boundary regression tests in src/test/java/com/indenova/esigna/cyberblink/architecture/MessageModuleArchitectureTest.java
- [ ] T044 [P] Add failing integration test proving `AccessLink` remains valid until consumption and does not expire by elapsed time alone in src/test/java/com/indenova/esigna/cyberblink/integration/message/AccessLinkNonExpiryTest.java
- [ ] T045 [P] Add failing integration test for destruction-failure retry and audit recovery in src/test/java/com/indenova/esigna/cyberblink/integration/message/RetryFailedDestructionFlowTest.java
- [ ] T046 [P] Add failing sender-status freshness test for the 30-second target in webapp/src/features/messages/status/MessageStatusPolling.spec.ts
- [ ] T047 Implement retry failed-destruction use case in src/main/java/com/indenova/esigna/cyberblink/application/message/RetryFailedDestructionUseCase.java
- [ ] T048 [P] Implement operational retry HTTP adapter for failed destruction in src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/DestructionRecoveryController.java
- [ ] T049 [P] Implement sender status polling and freshness behavior in webapp/src/features/messages/status/useMessageStatus.ts
- [ ] T050 Update verification steps and branch-gate notes in specs/enviar-recibir-mensajes/quickstart.md
- [ ] T051 Update operational recovery and replay-handling notes in HELP.md

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Starts immediately and establishes tooling plus the branch-hygiene gate.
- **Foundational (Phase 2)**: Depends on Setup completion and blocks all user stories.
- **User Stories (Phases 3-5)**: Depend on Foundational completion.
- **Polish (Phase 6)**: Depends on all user stories being complete.

### User Story Dependencies

- **User Story 1 (P1)**: Starts after Phase 2 and delivers the MVP sender flow.
- **User Story 2 (P1)**: Starts after Phase 2 and uses messages created by US1 but remains independently testable with seeded records or API-created fixtures.
- **User Story 3 (P2)**: Starts after Phase 2 and depends on the shared metadata model, not on the UI of prior stories.

### Within Each User Story

- Tests MUST be written and fail before implementation.
- Application use cases depend on completed domain and port definitions.
- HTTP adapters depend on use cases.
- Vue views depend on the corresponding client hooks and shared app shell.

### Parallel Opportunities

- Setup tasks `T003`-`T006` can run in parallel after `T002`.
- Foundational tests `T007`-`T010` can run in parallel.
- Foundational implementation tasks `T012`-`T016` can run in parallel after `T011`.
- User story test tasks marked `[P]` can run in parallel within each story.
- Frontend and backend implementation tasks marked `[P]` can run in parallel once the story use case contract is stable.

---

## Parallel Example: User Story 1

```bash
# Parallel tests for User Story 1
T018 src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/CreateMessageControllerTest.java
T019 src/test/java/com/indenova/esigna/cyberblink/application/message/CreateMessageUseCaseTest.java
T020 webapp/src/features/messages/send/SendMessageView.spec.ts

# Parallel implementation after T021
T022 src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/CreateMessageController.java
T023 webapp/src/services/messageApi.ts
```

## Parallel Example: User Story 2

```bash
# Parallel tests for User Story 2
T026 src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageAccessControllerTest.java
T027 src/test/java/com/indenova/esigna/cyberblink/integration/message/PrepareAndAckMessageFlowTest.java
T028 webapp/src/features/messages/access/MessageAccessView.spec.ts

# Parallel implementation after T029 and T030
T031 src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageAccessController.java
T032 src/main/java/com/indenova/esigna/cyberblink/adapters/outbound/persistence/DeliverySessionEntity.java
T033 webapp/src/features/messages/access/useMessageAccess.ts
```

## Parallel Example: User Story 3

```bash
# Parallel tests for User Story 3
T035 src/test/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageStatusControllerTest.java
T036 src/test/java/com/indenova/esigna/cyberblink/application/message/GetMessageStatusUseCaseTest.java
T037 webapp/src/features/messages/status/MessageStatusView.spec.ts

# Parallel implementation after T038
T039 src/main/java/com/indenova/esigna/cyberblink/adapters/inbound/http/MessageStatusController.java
T040 webapp/src/features/messages/status/useMessageStatus.ts
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 and confirm feature-branch isolation.
2. Complete Phase 2 to establish encrypted edge handling, storage sharding, and theme shell.
3. Complete Phase 3 and validate sender creation end-to-end.
4. Stop and demo the MVP sender flow.

### Incremental Delivery

1. Setup + Foundational establish shared architecture.
2. Deliver User Story 1 and validate message creation.
3. Deliver User Story 2 and validate one-time recipient access.
4. Deliver User Story 3 and validate sender status visibility.
5. Finish with cross-story Cypress and architecture regression coverage.

### Parallel Team Strategy

1. One engineer handles backend ports/adapters while another prepares frontend scaffolding during Setup/Foundational phases.
2. After Phase 2, one engineer can build backend use cases/controllers while another builds story-specific Vue hooks and views.
3. Final polish can run in parallel between E2E coverage and documentation updates.

---

## Notes

- `[P]` means the task can be worked independently once listed dependencies are satisfied.
- Every story remains independently testable and demoable.
- Branch hygiene remains a hard gate before implementation starts.
- Make ports, adapters, and use cases explicit in code review and implementation.
