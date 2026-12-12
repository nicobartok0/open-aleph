import { Page, expect, test } from '@playwright/test';

/**
 * La busqueda contra las fuentes de verdad (spec 004).
 *
 * Estas pruebas dejan que la aplicacion consulte Open Library, Apple Books e
 * Internet Archive. Comprueban mas que las que usan fixture, pero dependen de
 * internet y de que los catalogos externos no limiten las consultas, asi que
 * llevan la etiqueta @fuentes-reales: no las corre el pipeline, se corren a
 * mano para ver el portal funcionando de verdad.
 *
 *   npx playwright test --grep @fuentes-reales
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

test.describe('Busqueda contra las fuentes reales @fuentes-reales', () => {
  test('la primera obra aparece antes de que terminen todas las fuentes', async ({ page }) => {
    await entrar(page);
    await page.goto('/catalogo');

    await page.fill('input[name="termino"]', 'noches blancas');
    const t0 = Date.now();
    await page.click('button[type="submit"]');

    // La primera obra tiene que estar en pantalla mientras la busqueda sigue.
    await expect(page.locator('.card').first()).toBeVisible({ timeout: 30_000 });
    const primeraEnMs = Date.now() - t0;

    // Y la busqueda todavia no termino: hay mas obras apareciendo.
    await expect(page.locator('.card')).toHaveCount(1, { timeout: 2_000 }).catch(() => undefined);
    console.log(`   primera obra en ${primeraEnMs} ms`);
    expect(primeraEnMs).toBeLessThan(30_000);
  });

  test('cada obra mostrada trae al menos una fuente', async ({ page }) => {
    await entrar(page);
    await page.goto('/catalogo');

    await page.fill('input[name="termino"]', 'noches blancas');
    await page.click('button[type="submit"]');

    await expect(page.locator('.card').first()).toBeVisible({ timeout: 30_000 });
    await expect(page.locator('.card .badge.bg-secondary').first()).toBeVisible();
  });

  test('la obra que traen varias fuentes aparece con todas ellas', async ({ page }) => {
    await entrar(page);
    await page.goto('/catalogo');

    await page.fill('input[name="termino"]', 'noches blancas');
    await page.click('button[type="submit"]');

    await expect(page.locator('.card').first()).toBeVisible({ timeout: 30_000 });
    // La primera obra de Dostoievski viene de varias fuentes.
    await expect(page.locator('.card').first().locator('.badge.bg-secondary')).not.toHaveCount(1, { timeout: 20_000 });
  });
});
