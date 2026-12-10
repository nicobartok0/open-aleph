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

describe('Prestamo e2e test', () => {
  const prestamoPageUrl = '/prestamo';
  let username: string;
  let password: string;
  // const prestamoSample = {"prestadoEn":"2023-12-15T08:43:34.810Z","venceEn":"2023-12-14T19:57:21.073Z"};

  let prestamo;
  // let ejemplar;
  // let user;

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
      url: '/api/ejemplars',
      body: {"codigoBarras":"gee slimy stupendous","estado":"PRESTADO","ubicacion":"than marathon"},
    }).then(({ body }) => {
      ejemplar = body;
    });
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/api/users',
      body: {"login":"JoseEmilio_SuarezPolanco83","firstName":"Rosalia","lastName":"Jaimes Betancourt","email":"Dorotea83@yahoo.com","langKey":"ignorance ","imageUrl":"scarily"},
    }).then(({ body }) => {
      user = body;
    });
  });
   */

  beforeEach(() => {
    cy.intercept('GET', '/api/prestamos+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/prestamos').as('postEntityRequest');
    cy.intercept('DELETE', '/api/prestamos/*').as('deleteEntityRequest');
  });

  /* Disabled due to incompatibility
  beforeEach(() => {
    // Simulate relationships api for better performance and reproducibility.
    cy.intercept('GET', '/api/ejemplars', {
      statusCode: 200,
      body: [ejemplar],
    });

    cy.intercept('GET', '/api/users', {
      statusCode: 200,
      body: [user],
    });

  });
   */

  afterEach(() => {
    if (prestamo) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/prestamos/${prestamo.id}`,
      }).then(() => {
        prestamo = undefined;
      });
    }
  });

  /* Disabled due to incompatibility
  afterEach(() => {
    if (ejemplar) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/ejemplars/${ejemplar.id}`,
      }).then(() => {
        ejemplar = undefined;
      });
    }
    if (user) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/users/${user.id}`,
      }).then(() => {
        user = undefined;
      });
    }
  });
   */

  it('Prestamos menu should load Prestamos page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('prestamo');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Prestamo').should('exist');
    cy.location('pathname').should('eq', prestamoPageUrl);
  });

  describe('Prestamo page', () => {
    it('should have translated page title', () => {
      cy.visit(prestamoPageUrl);
      cy.getEntityHeading('Prestamo').should('not.contain', 'openAlephApp.prestamo.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(prestamoPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Prestamo page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${prestamoPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Prestamo');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', prestamoPageUrl);
      });
    });

    describe('with existing value', () => {
      /* Disabled due to incompatibility
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/prestamos',
          body: {
            ...prestamoSample,
            ejemplar: ejemplar,
            usuario: user,
          },
        }).then(({ body }) => {
          prestamo = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/prestamos+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/prestamos?page=0&size=20>; rel="last",<http://localhost/api/prestamos?page=0&size=20>; rel="first"',
              },
              body: [prestamo],
            }
          ).as('entitiesRequestInternal');
        });

        cy.visit(prestamoPageUrl);

        cy.wait('@entitiesRequestInternal');
      });
       */

      beforeEach(function () {
        cy.visit(prestamoPageUrl);

        cy.wait('@entitiesRequest').then(({ response }) => {
          if (response?.body.length === 0) {
            this.skip();
          }
        });
      });

      it('detail button click should load details Prestamo page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('prestamo');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', prestamoPageUrl);
      });

      it('edit button click should load edit Prestamo page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Prestamo');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', prestamoPageUrl);
      });

      it('edit button click should load edit Prestamo page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Prestamo');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', prestamoPageUrl);
      });

      // Reason: cannot create a required entity with relationship with required relationships.
      it.skip('last delete button click should delete instance of Prestamo', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('prestamo').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', prestamoPageUrl);

        prestamo = undefined;
      });
    });
  });

  describe('new Prestamo page', () => {
    beforeEach(() => {
      cy.visit(prestamoPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Prestamo');
    });

    // Reason: cannot create a required entity with relationship with required relationships.
    it.skip('should create an instance of Prestamo', () => {
      cy.get(`[data-cy="prestadoEn"]`).type('2023-12-15T01:30');
      cy.get(`[data-cy="prestadoEn"]`).blur();
      cy.get(`[data-cy="prestadoEn"]`).should('have.value', '2023-12-15T01:30');

      cy.get(`[data-cy="venceEn"]`).type('2023-12-15T15:09');
      cy.get(`[data-cy="venceEn"]`).blur();
      cy.get(`[data-cy="venceEn"]`).should('have.value', '2023-12-15T15:09');

      cy.get(`[data-cy="devueltoEn"]`).type('2023-12-15T00:33');
      cy.get(`[data-cy="devueltoEn"]`).blur();
      cy.get(`[data-cy="devueltoEn"]`).should('have.value', '2023-12-15T00:33');

      cy.get(`[data-cy="notas"]`).type('flu beneath');
      cy.get(`[data-cy="notas"]`).should('have.value', 'flu beneath');

      cy.get(`[data-cy="ejemplar"]`).select(1);
      cy.get(`[data-cy="usuario"]`).select(1);

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        prestamo = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', prestamoPageUrl);
    });
  });
});
