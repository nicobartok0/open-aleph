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

describe('Ejemplar e2e test', () => {
  const ejemplarPageUrl = '/ejemplar';
  let username: string;
  let password: string;
  // const ejemplarSample = {"codigoBarras":"inasmuch anxiously ouch","estado":"DESTRUIDO","ubicacion":"tomorrow because"};

  let ejemplar;
  // let edicion;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  /* Disabled due to incompatibility
  beforeEach(() => {
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/api/edicions',
      body: {"isbn":"disarm","editorial":"joshingly","anioEdicion":-427,"paginas":16166,"idioma":"DE","idRemoto":"pro hygienic eek","enlaceLectura":"unlike shore","formatoLectura":"HTML"},
    }).then(({ body }) => {
      edicion = body;
    });
  });
   */

  beforeEach(() => {
    cy.intercept('GET', '/api/ejemplars+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/ejemplars').as('postEntityRequest');
    cy.intercept('DELETE', '/api/ejemplars/*').as('deleteEntityRequest');
  });

  /* Disabled due to incompatibility
  beforeEach(() => {
    // Simulate relationships api for better performance and reproducibility.
    cy.intercept('GET', '/api/edicions', {
      statusCode: 200,
      body: [edicion],
    });

    cy.intercept('GET', '/api/prestamos', {
      statusCode: 200,
      body: [],
    });

  });
   */

  afterEach(() => {
    if (ejemplar) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/ejemplars/${ejemplar.id}`,
      }).then(() => {
        ejemplar = undefined;
      });
    }
  });

  /* Disabled due to incompatibility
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
   */

  it('Ejemplars menu should load Ejemplars page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('ejemplar');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Ejemplar').should('exist');
    cy.location('pathname').should('eq', ejemplarPageUrl);
  });

  describe('Ejemplar page', () => {
    it('should have translated page title', () => {
      cy.visit(ejemplarPageUrl);
      cy.getEntityHeading('Ejemplar').should('not.contain', 'openAlephApp.ejemplar.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(ejemplarPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Ejemplar page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${ejemplarPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Ejemplar');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', ejemplarPageUrl);
      });
    });

    describe('with existing value', () => {
      /* Disabled due to incompatibility
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/ejemplars',
          body: {
            ...ejemplarSample,
            edicion: edicion,
          },
        }).then(({ body }) => {
          ejemplar = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/ejemplars+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/ejemplars?page=0&size=20>; rel="last",<http://localhost/api/ejemplars?page=0&size=20>; rel="first"',
              },
              body: [ejemplar],
            }
          ).as('entitiesRequestInternal');
        });

        cy.visit(ejemplarPageUrl);

        cy.wait('@entitiesRequestInternal');
      });
       */

      beforeEach(function () {
        cy.visit(ejemplarPageUrl);

        cy.wait('@entitiesRequest').then(({ response }) => {
          if (response?.body.length === 0) {
            this.skip();
          }
        });
      });

      it('detail button click should load details Ejemplar page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('ejemplar');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', ejemplarPageUrl);
      });

      it('edit button click should load edit Ejemplar page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Ejemplar');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', ejemplarPageUrl);
      });

      it('edit button click should load edit Ejemplar page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Ejemplar');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', ejemplarPageUrl);
      });

      // Reason: cannot create a required entity with relationship with required relationships.
      it.skip('last delete button click should delete instance of Ejemplar', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('ejemplar').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', ejemplarPageUrl);

        ejemplar = undefined;
      });
    });
  });

  describe('new Ejemplar page', () => {
    beforeEach(() => {
      cy.visit(ejemplarPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Ejemplar');
    });

    // Reason: cannot create a required entity with relationship with required relationships.
    it.skip('should create an instance of Ejemplar', () => {
      cy.get(`[data-cy="codigoBarras"]`).type('ha');
      cy.get(`[data-cy="codigoBarras"]`).should('have.value', 'ha');

      cy.get(`[data-cy="estado"]`).select('PRESTADO');

      cy.get(`[data-cy="ubicacion"]`).type('gee');
      cy.get(`[data-cy="ubicacion"]`).should('have.value', 'gee');

      cy.get(`[data-cy="edicion"]`).select(1);

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        ejemplar = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', ejemplarPageUrl);
    });
  });
});
