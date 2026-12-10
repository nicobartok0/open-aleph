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

describe('ResultadoDeConsulta e2e test', () => {
  const resultadoDeConsultaPageUrl = '/resultado-de-consulta';
  let username: string;
  let password: string;
  const resultadoDeConsultaSample = { idRemoto: 'gee if honored', tituloCrudo: 'than even' };

  let resultadoDeConsulta;
  let consulta;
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
      url: '/api/consultas',
      body: {
        termino: 'whoever',
        ejecutadaEn: '2023-12-15T15:28:33.160Z',
        duracionMs: 575501,
        cantidadTotal: 14358,
        cantidadFusionada: 20662,
        exito: false,
      },
    }).then(({ body }) => {
      consulta = body;
    });
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/api/fuentes',
      body: { nombre: 'mythology institute', apiUrl: 'abandoned duh', activa: false, timeoutMs: 7402 },
    }).then(({ body }) => {
      fuente = body;
    });
  });

  beforeEach(() => {
    cy.intercept('GET', '/api/resultado-de-consultas+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/api/resultado-de-consultas').as('postEntityRequest');
    cy.intercept('DELETE', '/api/resultado-de-consultas/*').as('deleteEntityRequest');
  });

  beforeEach(() => {
    // Simulate relationships api for better performance and reproducibility.
    cy.intercept('GET', '/api/consultas', {
      statusCode: 200,
      body: [consulta],
    });

    cy.intercept('GET', '/api/fuentes', {
      statusCode: 200,
      body: [fuente],
    });

    cy.intercept('GET', '/api/obras', {
      statusCode: 200,
      body: [],
    });
  });

  afterEach(() => {
    if (resultadoDeConsulta) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/resultado-de-consultas/${resultadoDeConsulta.id}`,
      }).then(() => {
        resultadoDeConsulta = undefined;
      });
    }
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
    if (fuente) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/api/fuentes/${fuente.id}`,
      }).then(() => {
        fuente = undefined;
      });
    }
  });

  it('ResultadoDeConsultas menu should load ResultadoDeConsultas page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('resultado-de-consulta');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('ResultadoDeConsulta').should('exist');
    cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
  });

  describe('ResultadoDeConsulta page', () => {
    it('should have translated page title', () => {
      cy.visit(resultadoDeConsultaPageUrl);
      cy.getEntityHeading('ResultadoDeConsulta').should('not.contain', 'openAlephApp.resultadoDeConsulta.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(resultadoDeConsultaPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create ResultadoDeConsulta page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${resultadoDeConsultaPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('ResultadoDeConsulta');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/api/resultado-de-consultas',
          body: {
            ...resultadoDeConsultaSample,
            consulta,
            fuente,
          },
        }).then(({ body }) => {
          resultadoDeConsulta = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/api/resultado-de-consultas+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/api/resultado-de-consultas?page=0&size=20>; rel="last",<http://localhost/api/resultado-de-consultas?page=0&size=20>; rel="first"',
              },
              body: [resultadoDeConsulta],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(resultadoDeConsultaPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details ResultadoDeConsulta page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('resultadoDeConsulta');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
      });

      it('edit button click should load edit ResultadoDeConsulta page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('ResultadoDeConsulta');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
      });

      it('edit button click should load edit ResultadoDeConsulta page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('ResultadoDeConsulta');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
      });

      it('last delete button click should delete instance of ResultadoDeConsulta', () => {
        cy.get(entityDeleteButtonSelector).last().click();
        cy.getEntityDeleteDialogHeading('resultadoDeConsulta').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);

        resultadoDeConsulta = undefined;
      });
    });
  });

  describe('new ResultadoDeConsulta page', () => {
    beforeEach(() => {
      cy.visit(resultadoDeConsultaPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('ResultadoDeConsulta');
    });

    it('should create an instance of ResultadoDeConsulta', () => {
      cy.get(`[data-cy="idRemoto"]`).type('only meh unfortunately');
      cy.get(`[data-cy="idRemoto"]`).should('have.value', 'only meh unfortunately');

      cy.get(`[data-cy="tituloCrudo"]`).type('enthusiastically eek');
      cy.get(`[data-cy="tituloCrudo"]`).should('have.value', 'enthusiastically eek');

      cy.get(`[data-cy="autorCrudo"]`).type('probate');
      cy.get(`[data-cy="autorCrudo"]`).should('have.value', 'probate');

      cy.get(`[data-cy="anioCrudo"]`).type('567');
      cy.get(`[data-cy="anioCrudo"]`).should('have.value', '567');

      cy.get(`[data-cy="puntaje"]`).type('0.65');
      cy.get(`[data-cy="puntaje"]`).should('have.value', '0.65');

      cy.get(`[data-cy="consulta"]`).select(1);
      cy.get(`[data-cy="fuente"]`).select(1);

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        resultadoDeConsulta = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', resultadoDeConsultaPageUrl);
    });
  });
});
