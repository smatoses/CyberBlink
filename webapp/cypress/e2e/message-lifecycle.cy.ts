describe('message lifecycle', () => {
  it('covers sender, recipient, and replay prevention', () => {
    const rawKey = Uint8Array.from({ length: 32 }, () => 1)
    const accessKey = btoa(String.fromCharCode(...rawKey))
      .replace(/\+/g, '-')
      .replace(/\//g, '_')
      .replace(/=+$/, '')

    cy.intercept('POST', '/api/messages', {
      statusCode: 201,
      body: {
        accessUrl: `/access/locator-123#k=${accessKey}`,
        statusUrl: '/status/status-123',
      },
    }).as('createMessage')

    cy.visit('/')
    cy.get('textarea').type('Mensaje de prueba')
    cy.contains('Enviar mensaje').click()
    cy.wait('@createMessage')
    cy.contains(`/access/locator-123#k=${accessKey}`).should('be.visible')
    cy.contains('/status/status-123').should('be.visible')

    cy.intercept('GET', '/api/access/locator-123', {
      statusCode: 200,
      body: {
        status: 'PENDING',
        warning: 'Advertencia de prueba',
        canCancel: true,
        canAccept: true,
      },
    }).as('getWarning')
    cy.intercept('POST', '/api/access/locator-123/prepare', {
      statusCode: 200,
      body: {
        deliveryId: 'delivery-123',
        ackToken: 'ack-123',
        envelope: {
          formatVersion: '1',
          algorithm: 'AES/GCM/NoPadding',
          ciphertextBase64: 'SG9sYQ==',
          ivBase64: 'AQIDBAUGBwgJCgsM',
          aadBase64: null,
        },
      },
    }).as('prepareMessage')
    cy.intercept('POST', '/api/access/locator-123/ack', {
      statusCode: 204,
      body: '',
    }).as('ackMessage')

    cy.visit(`/access/locator-123#k=${accessKey}`)
    cy.wait('@getWarning')
    cy.contains('Advertencia de prueba').should('be.visible')
    cy.contains('Cancelar').click()
    cy.contains('cancelado sin consumir').should('be.visible')
    cy.window().then((win) => {
      cy.stub(win.crypto.subtle, 'decrypt').resolves(new TextEncoder().encode('Hola mundo').buffer)
    })
    cy.contains('Aceptar y descifrar').click()
    cy.wait('@prepareMessage')
    cy.wait('@ackMessage')
    cy.contains('Confirmación enviada y mensaje consumido.').should('be.visible')
    cy.contains('Contenido descifrado').should('be.visible')

    cy.intercept('GET', '/api/access/locator-123', {
      statusCode: 404,
      body: {},
    }).as('getWarningBlocked')
    cy.visit(`/access/locator-123?retry=1#k=${accessKey}`)
    cy.wait('@getWarningBlocked')
    cy.contains('Este enlace ya ha sido accedido o es incorrecto.').should('be.visible')
  })
})
