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

describe('Consulta e2e test', () => {
  const consultaPageUrl = '/consulta';
  let username: string;
  let password: string;
  const consultaSample = { termino: 'pip why like', ejecutadaEn: '2023-12-14T19:54:23.670Z', exito: false };

  let consulta;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/api/consultas+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/consultas').as('postEntityRequest');
    cy.intercept('DELETE', '/api/consultas/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (consulta) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/consultas/${consulta.id}`,
      }).then(() => {
        consulta = undefined;
      });
    }
  });

  it('Consultas menu should load Consultas page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('consulta');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Consulta').should('exist');
    cy.location('pathname').should('eq', consultaPageUrl);
  });

  describe('Consulta page', () => {
    it('should have translated page title', () => {
      cy.visit(consultaPageUrl);
      cy.getEntityHeading('Consulta').should('not.contain', 'openAlephApp.consulta.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(consultaPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Consulta page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${consultaPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('Consulta');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', consultaPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/consultas',
          body: consultaSample,
        }).then(({ body }) => {
          consulta = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/consultas+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/consultas?page=0&size=20>; rel="last",<http://localhost/api/consultas?page=0&size=20>; rel="first"',
              },
              body: [consulta],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(consultaPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Consulta page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('consulta');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', consultaPageUrl);
      });

      it('edit button click should load edit Consulta page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Consulta');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', consultaPageUrl);
      });

      it('edit button click should load edit Consulta page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Consulta');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', consultaPageUrl);
      });

      it('last delete button click should delete instance of Consulta', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('consulta').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', consultaPageUrl);

        consulta = undefined;
      });
    });
  });

  describe('new Consulta page', () => {
    beforeEach(() => {
      cy.visit(consultaPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Consulta');
    });

    it('should create an instance of Consulta', () => {
      cy.get(`[data-cy="termino"]`).type('deflect competent westernize');
      cy.get(`[data-cy="termino"]`).should('have.value', 'deflect competent westernize');

      cy.get(`[data-cy="ejecutadaEn"]`).type('2023-12-15T04:13');
      cy.get(`[data-cy="ejecutadaEn"]`).blur();
      cy.get(`[data-cy="ejecutadaEn"]`).should('have.value', '2023-12-15T04:13');

      cy.get(`[data-cy="duracionMs"]`).type('396463');
      cy.get(`[data-cy="duracionMs"]`).should('have.value', '396463');

      cy.get(`[data-cy="cantidadTotal"]`).type('16756');
      cy.get(`[data-cy="cantidadTotal"]`).should('have.value', '16756');

      cy.get(`[data-cy="cantidadFusionada"]`).type('22566');
      cy.get(`[data-cy="cantidadFusionada"]`).should('have.value', '22566');

      cy.get(`[data-cy="exito"]`).should('not.be.checked');
      cy.get(`[data-cy="exito"]`).click();
      cy.get(`[data-cy="exito"]`).should('be.checked');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        consulta = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', consultaPageUrl);
    });
  });
});
