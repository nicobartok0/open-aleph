import { Page, expect, test } from '@playwright/test';

/**
 * Pruebas E2E de la pantalla de busqueda (spec 004).
 *
 * Estas pruebas no dependen de internet: el navegador recibe una respuesta
 * preparada en lugar de la que dan las fuentes. Lo que se comprueba es la
 * pantalla: que las obras se muestren, que las de varias fuentes queden en un
 * solo recuadro y que se avise cuando no hay resultados.
 */

const USUARIO = 'admin';
const CLAVE = 'admin';

interface IFuente {
  nombre: string;
  idRemoto: string | null;
  puntaje: number | null;
}

interface IObra {
  titulo: string;
  tituloNormalizado: string;
  autor: string | null;
  autorNormalizado: string;
  anio: number | null;
  portadaUrl: string | null;
  fuentes: IFuente[];
}

const NOCHES_BLANCAS: IObra = {
  titulo: 'Noches Blancas',
  tituloNormalizado: 'noches blancas',
  autor: 'Fiodor Dostoyevski',
  autorNormalizado: 'dostoyevski,f',
  anio: 1929,
  portadaUrl: null,
  fuentes: [{ nombre: 'Open Library', idRemoto: '/works/OL36168612W', puntaje: null }],
};

const MISMA_OBRA_OTRA_FUENTE: IObra = {
  ...NOCHES_BLANCAS,
  fuentes: [{ nombre: 'Apple Books', idRemoto: '6753091512', puntaje: null }],
};

const CRIMEN_Y_CASTIGO: IObra = {
  titulo: 'Crimen y castigo',
  tituloNormalizado: 'crimen castigo',
  autor: 'Fiodor Dostoyevski',
  autorNormalizado: 'dostoyevski,f',
  anio: 1866,
  portadaUrl: null,
  fuentes: [{ nombre: 'Internet Archive', idRemoto: 'crimen-y-castigo', puntaje: null }],
};

const SIN_AUTOR: IObra = {
  titulo: 'Las Noches Blancas',
  tituloNormalizado: 'noches blancas',
  autor: null,
  autorNormalizado: '',
  anio: null,
  portadaUrl: null,
  fuentes: [{ nombre: 'Open Library', idRemoto: '/works/OL999X', puntaje: null }],
};

/** Arma un flujo de server sent events con las obras dadas. */
function flujo(obras: IObra[]): string {
  return obras.map(obra => `data: ${JSON.stringify(obra)}\n\n`).join('');
}

/** Le responde al navegador con un flujo preparado en vez de con la respuesta real. */
async function responderCon(page: Page, obras: IObra[]): Promise<void> {
  await page.route(/\/api\/catalogo\/busqueda/, route =>
    route.fulfill({
      status: 200,
      headers: { 'Content-Type': 'text/event-stream; charset=utf-8' },
      body: flujo(obras),
    }),
  );
}

async function entrar(page: Page): Promise<void> {
  await page.goto('/login');
  await page.fill('input[name="username"]', USUARIO);
  await page.fill('input[name="password"]', CLAVE);
  await page.click('button[type="submit"]');
  await page.waitForURL(url => !url.pathname.includes('/login'));
}

async function buscar(page: Page, termino: string): Promise<void> {
  await page.fill('input[name="termino"]', termino);
  await page.click('button[type="submit"]');
}

test.describe('Pantalla de busqueda', () => {
  test('la misma obra de dos fuentes aparece una sola vez, con sus dos fuentes', async ({ page }) => {
    await responderCon(page, [NOCHES_BLANCAS, MISMA_OBRA_OTRA_FUENTE, CRIMEN_Y_CASTIGO]);
    await entrar(page);
    await page.goto('/catalogo');

    await buscar(page, 'noches blancas');

    // Dos obras en pantalla: la que viene de dos fuentes es una sola.
    await expect(page.locator('.obra-card')).toHaveCount(2);

    const primera = page.locator('.obra-card').first();
    await expect(primera.locator('.card-title')).toHaveText('Noches Blancas');
    await expect(primera.locator('.badge.bg-secondary')).toHaveText(['Open Library', 'Apple Books']);
  });

  test('una obra sin autor se muestra con el autor desconocido', async ({ page }) => {
    await responderCon(page, [SIN_AUTOR]);
    await entrar(page);
    await page.goto('/catalogo');

    await buscar(page, 'noches blancas');

    await expect(page.locator('.obra-card')).toHaveCount(1);
    await expect(page.locator('.obra-card')).toContainText('Autor desconocido');
  });

  test('una busqueda sin coincidencias avisa que no encontro nada', async ({ page }) => {
    await responderCon(page, []);
    await entrar(page);
    await page.goto('/catalogo');

    await buscar(page, 'zxqwerty');

    await expect(page.locator('.obra-card')).toHaveCount(0);
    await expect(page.locator('text=No se encontraron obras')).toBeVisible();
  });

  test('sin sesion iniciada la pantalla de busqueda va al login', async ({ page }) => {
    await page.goto('/catalogo');

    await expect(page).toHaveURL(/\/login/);
  });
});
