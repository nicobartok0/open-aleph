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

describe('Obra e2e test', () => {
  const obraPageUrl = '/obra';
  let username: string;
  let password: string;
  const obraSample = { titulo: 'or deprave mmm', tituloNormalizado: 'stiff verify weary' };

  let obra;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/api/obras+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/obras').as('postEntityRequest');
    cy.intercept('DELETE', '/api/obras/*').as('deleteEntityRequest');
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
  });

  it('Obras menu should load Obras page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('obra');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Obra').should('exist');
    cy.location('pathname').should('eq', obraPageUrl);
  });

  describe('Obra page', () => {
    it('should have translated page title', () => {
      cy.visit(obraPageUrl);
      cy.getEntityHeading('Obra').should('not.contain', 'openAlephApp.obra.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(obraPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Obra page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${obraPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Obra');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', obraPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/obras',
          body: obraSample,
        }).then(({ body }) => {
          obra = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/obras+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/obras?page=0&size=20>; rel="last",<http://localhost/api/obras?page=0&size=20>; rel="first"',
              },
              body: [obra],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(obraPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Obra page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('obra');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', obraPageUrl);
      });

      it('edit button click should load edit Obra page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Obra');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', obraPageUrl);
      });

      it('edit button click should load edit Obra page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Obra');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', obraPageUrl);
      });

      it('last delete button click should delete instance of Obra', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('obra').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', obraPageUrl);

        obra = undefined;
      });
    });
  });

  describe('new Obra page', () => {
    beforeEach(() => {
      cy.visit(obraPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Obra');
    });

    it('should create an instance of Obra', () => {
      cy.get(`[data-cy="titulo"]`).type('fortunate scorpion');
      cy.get(`[data-cy="titulo"]`).should('have.value', 'fortunate scorpion');

      cy.get(`[data-cy="tituloNormalizado"]`).type('decryption print');
      cy.get(`[data-cy="tituloNormalizado"]`).should('have.value', 'decryption print');

      cy.get(`[data-cy="anioOriginal"]`).type('556');
      cy.get(`[data-cy="anioOriginal"]`).should('have.value', '556');

      cy.get(`[data-cy="sinopsis"]`).type('yahoo once');
      cy.get(`[data-cy="sinopsis"]`).should('have.value', 'yahoo once');

      cy.get(`[data-cy="portadaUrl"]`).type('grimy delight');
      cy.get(`[data-cy="portadaUrl"]`).should('have.value', 'grimy delight');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        obra = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', obraPageUrl);
    });
  });
});
