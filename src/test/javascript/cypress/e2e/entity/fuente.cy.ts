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

describe('Fuente e2e test', () => {
  const fuentePageUrl = '/fuente';
  let username: string;
  let password: string;
  const fuenteSample = { nombre: 'sand uh-huh', activa: true };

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
    cy.intercept('GET', '/api/fuentes+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/fuentes').as('postEntityRequest');
    cy.intercept('DELETE', '/api/fuentes/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (fuente) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/fuentes/${fuente.id}`,
      }).then(() => {
        fuente = undefined;
      });
    }
  });

  it('Fuentes menu should load Fuentes page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('fuente');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Fuente').should('exist');
    cy.location('pathname').should('eq', fuentePageUrl);
  });

  describe('Fuente page', () => {
    it('should have translated page title', () => {
      cy.visit(fuentePageUrl);
      cy.getEntityHeading('Fuente').should('not.contain', 'openAlephApp.fuente.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(fuentePageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Fuente page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${fuentePageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Fuente');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', fuentePageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/fuentes',
          body: fuenteSample,
        }).then(({ body }) => {
          fuente = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/fuentes+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              body: [fuente],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(fuentePageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Fuente page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('fuente');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', fuentePageUrl);
      });

      it('edit button click should load edit Fuente page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Fuente');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', fuentePageUrl);
      });

      it('edit button click should load edit Fuente page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Fuente');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', fuentePageUrl);
      });

      it('last delete button click should delete instance of Fuente', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('fuente').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', fuentePageUrl);

        fuente = undefined;
      });
    });
  });

  describe('new Fuente page', () => {
    beforeEach(() => {
      cy.visit(fuentePageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Fuente');
    });

    it('should create an instance of Fuente', () => {
      cy.get(`[data-cy="nombre"]`).type('scornful provided');
      cy.get(`[data-cy="nombre"]`).should('have.value', 'scornful provided');

      cy.get(`[data-cy="apiUrl"]`).type('yum');
      cy.get(`[data-cy="apiUrl"]`).should('have.value', 'yum');

      cy.get(`[data-cy="activa"]`).should('not.be.checked');
      cy.get(`[data-cy="activa"]`).click();
      cy.get(`[data-cy="activa"]`).should('be.checked');

      cy.get(`[data-cy="timeoutMs"]`).type('1563');
      cy.get(`[data-cy="timeoutMs"]`).should('have.value', '1563');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        fuente = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', fuentePageUrl);
    });
  });
});
