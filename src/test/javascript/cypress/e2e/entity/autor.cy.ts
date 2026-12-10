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

describe('Autor e2e test', () => {
  const autorPageUrl = '/autor';
  let username: string;
  let password: string;
  const autorSample = { nombre: 'small mmm', nombreNormalizado: 'boo whenever' };

  let autor;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/api/autors+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/autors').as('postEntityRequest');
    cy.intercept('DELETE', '/api/autors/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (autor) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/autors/${autor.id}`,
      }).then(() => {
        autor = undefined;
      });
    }
  });

  it('Autors menu should load Autors page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('autor');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Autor').should('exist');
    cy.location('pathname').should('eq', autorPageUrl);
  });

  describe('Autor page', () => {
    it('should have translated page title', () => {
      cy.visit(autorPageUrl);
      cy.getEntityHeading('Autor').should('not.contain', 'openAlephApp.autor.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(autorPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Autor page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${autorPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Autor');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', autorPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/autors',
          body: autorSample,
        }).then(({ body }) => {
          autor = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/autors+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              body: [autor],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(autorPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Autor page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('autor');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', autorPageUrl);
      });

      it('edit button click should load edit Autor page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Autor');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', autorPageUrl);
      });

      it('edit button click should load edit Autor page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Autor');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', autorPageUrl);
      });

      it('last delete button click should delete instance of Autor', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('autor').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', autorPageUrl);

        autor = undefined;
      });
    });
  });

  describe('new Autor page', () => {
    beforeEach(() => {
      cy.visit(autorPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Autor');
    });

    it('should create an instance of Autor', () => {
      cy.get(`[data-cy="nombre"]`).type('happily worriedly anenst');
      cy.get(`[data-cy="nombre"]`).should('have.value', 'happily worriedly anenst');

      cy.get(`[data-cy="nombreNormalizado"]`).type('amongst');
      cy.get(`[data-cy="nombreNormalizado"]`).should('have.value', 'amongst');

      cy.get(`[data-cy="anioNacimiento"]`).type('-874');
      cy.get(`[data-cy="anioNacimiento"]`).should('have.value', '-874');

      cy.get(`[data-cy="anioFallecimiento"]`).type('608');
      cy.get(`[data-cy="anioFallecimiento"]`).should('have.value', '608');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        autor = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', autorPageUrl);
    });
  });
});
