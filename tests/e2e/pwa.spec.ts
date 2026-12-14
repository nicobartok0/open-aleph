import { Page, expect, test } from '@playwright/test';

/**
 * Pruebas de la PWA (spec 003).
 *
 * El service worker es el que hace que el portal se pueda instalar y siga
 * funcionando sin conexion. Estas pruebas comprueban las dos cosas: que se
 * registre y que el manifest sea instalable, y que al quedarnos sin red la
 * ultima busqueda siga en pantalla.
 */

const USUARIO = 'admin';
const CLAVE = 'admin';

async function entrar(page: Page): Promise<void> {
  await page.goto('/login');
  await page.fill('input[name="username"]', USUARIO);
  await page.fill('input[name="password"]', CLAVE);
  await page.click('button[type="submit"]');
  await page.waitForURL(url => !url.pathname.includes('/login'));
}

/** Abre la pantalla de busqueda y espera a que el service worker este activo. */
async function abrirCatalogo(page: Page): Promise<void> {
  await page.goto('/catalogo');
  await page.evaluate(() => navigator.serviceWorker.ready);
}

test.describe('PWA', () => {
  test('el service worker se registra y el manifest es instalable', async ({ page }) => {
    await entrar(page);
    await abrirCatalogo(page);

    const serviceWorker = await page.evaluate(async () => {
      const registro = await navigator.serviceWorker.ready;
      return { scope: registro.scope, url: registro.active?.scriptURL ?? '' };
    });
    expect(serviceWorker.url).toContain('/sw.js');
    expect(serviceWorker.scope).toContain('/');

    const manifest = await page.evaluate(async () => {
      const link = document.querySelector('link[rel=manifest]');
      if (!link) {
        return null;
      }
      const respuesta = await fetch(link.href);
      return await respuesta.json();
    });
    expect(manifest).not.toBeNull();
    expect(manifest.display).toBe('standalone');
    expect(manifest.icons.length).toBeGreaterThanOrEqual(2);
    expect(manifest.start_url).toBe('/catalogo');
  });

  test('sin conexion se sigue viendo la ultima busqueda', async ({ page, context }) => {
    await entrar(page);
    await abrirCatalogo(page);

    // Recien cargada, la pagina todavia no la controla el service worker:
    // hay que recargarla para que las peticiones pasen por el.
    await page.reload();
    await page.evaluate(() => navigator.serviceWorker.ready);
    await page.waitForTimeout(2000);

    // Una busqueda con red, para que la respuesta quede en la cache.
    await page.fill('input[name="termino"]', 'noches blancas');
    await page.click('button[type="submit"]');
    await expect(page.locator('.obra-card').first()).toBeVisible({ timeout: 60_000 });

    // La respuesta se cachea entera recien cuando el stream se cierra: hay que
    // esperar a que la busqueda termine, si no se cuenta a medias y se corta
    // el stream antes de que quede guardado.
    await expect(page.locator('.badge.bg-info')).toHaveCount(0, { timeout: 60_000 });
    const conRed = await page.locator('.obra-card').count();
    expect(conRed).toBeGreaterThan(0);

    // Sin red: el shell sale de la cache y la respuesta tambien.
    await context.setOffline(true);
    await page.reload();
    await expect(page.locator('.obra-card').first()).toBeVisible({ timeout: 30_000 });
    expect(await page.locator('.obra-card').count()).toBe(conRed);
    await expect(page.locator('input[name="termino"]')).toHaveValue('noches blancas');
  });
});
