import {
  entityConfirmDeleteButtonSelector,
  entityCreateButtonSelector,
  entityCreateCancelButtonSelector,
  entityCreateSaveButtonSelector,
  entityDeleteButtonSelector,
  entityDetailsBackButtonSelector,
  entityDetailsButtonSelector,
  entityEditButtonSelector,
  entityTableSelector,
} from '../../support/entity';

describe('Edicion e2e test', () => {
  const edicionPageUrl = '/edicion';
  let username: string;
  let password: string;
  const edicionSample = { idioma: 'EN' };

  let edicion;
  let obra;
  let fuente;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/api/obras',
      body: {
        titulo: 'fine valentine elegantly',
        tituloNormalizado: 'blindly eek determined',
        anioOriginal: -658,
        sinopsis: 'even satisfy',
        portadaUrl: 'knottily',
      },
    }).then(({ body }) => {
      obra = body;
    });
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/api/fuentes',
      body: { nombre: 'zowie er jut', apiUrl: 'emphasise lost sock', activa: false, timeoutMs: 1709 },
    }).then(({ body }) => {
      fuente = body;
    });
  });

  beforeEach(() => {
    cy.intercept('GET', '/api/edicions+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/edicions').as('postEntityRequest');
    cy.intercept('DELETE', '/api/edicions/*').as('deleteEntityRequest');
  });

  beforeEach(() => {
    // Simulate relationships api for better performance and reproducibility.
    cy.intercept('GET', '/api/obras', {
      statusCode: 200,
      body: [obra],
    });

    cy.intercept('GET', '/api/fuentes', {
      statusCode: 200,
      body: [fuente],
    });

    cy.intercept('GET', '/api/ejemplars', {
      statusCode: 200,
      body: [],
    });
  });

  afterEach(() => {
    if (edicion) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/edicions/${edicion.id}`,
      }).then(() => {
        edicion = undefined;
      });
    }
  });

  afterEach(() => {
    if (obra) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/obras/${obra.id}`,
      }).then(() => {
        obra = undefined;
      });
    }
    if (fuente) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/fuentes/${fuente.id}`,
      }).then(() => {
        fuente = undefined;
      });
    }
  });

  it('Edicions menu should load Edicions page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('edicion');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Edicion').should('exist');
    cy.location('pathname').should('eq', edicionPageUrl);
  });

  describe('Edicion page', () => {
    it('should have translated page title', () => {
      cy.visit(edicionPageUrl);
      cy.getEntityHeading('Edicion').should('not.contain', 'openAlephApp.edicion.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(edicionPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Edicion page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${edicionPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Edicion');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', edicionPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/edicions',
          body: {
            ...edicionSample,
            obra,
            fuente,
          },
        }).then(({ body }) => {
          edicion = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/edicions+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/edicions?page=0&size=20>; rel="last",<http://localhost/api/edicions?page=0&size=20>; rel="first"',
              },
              body: [edicion],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(edicionPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Edicion page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('edicion');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', edicionPageUrl);
      });

      it('edit button click should load edit Edicion page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Edicion');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', edicionPageUrl);
      });

      it('edit button click should load edit Edicion page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Edicion');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', edicionPageUrl);
      });

      it('last delete button click should delete instance of Edicion', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('edicion').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', edicionPageUrl);

        edicion = undefined;
      });
    });
  });

  describe('new Edicion page', () => {
    beforeEach(() => {
      cy.visit(edicionPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Edicion');
    });

    it('should create an instance of Edicion', () => {
      cy.get(`[data-cy="isbn"]`).type('outside profuse tech');
      cy.get(`[data-cy="isbn"]`).should('have.value', 'outside profuse tech');

      cy.get(`[data-cy="editorial"]`).type('monthly nudge subsidy');
      cy.get(`[data-cy="editorial"]`).should('have.value', 'monthly nudge subsidy');

      cy.get(`[data-cy="anioEdicion"]`).type('-2254');
      cy.get(`[data-cy="anioEdicion"]`).should('have.value', '-2254');

      cy.get(`[data-cy="paginas"]`).type('13150');
      cy.get(`[data-cy="paginas"]`).should('have.value', '13150');

      cy.get(`[data-cy="idioma"]`).select('ES');

      cy.get(`[data-cy="idRemoto"]`).type('weatherize afore');
      cy.get(`[data-cy="idRemoto"]`).should('have.value', 'weatherize afore');

      cy.get(`[data-cy="enlaceLectura"]`).type('outrank ack gadzooks');
      cy.get(`[data-cy="enlaceLectura"]`).should('have.value', 'outrank ack gadzooks');

      cy.get(`[data-cy="formatoLectura"]`).select('HTML');

      cy.get(`[data-cy="obra"]`).select(1);
      cy.get(`[data-cy="fuente"]`).select(1);

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        edicion = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', edicionPageUrl);
    });
  });
});
