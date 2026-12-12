import { defineConfig, devices } from '@playwright/test';

/**
 * Configuracion de las pruebas E2E del portal (spec 004).
 *
 * Las pruebas con fixture no necesitan internet ni las fuentes externas: el
 * navegador recibe una respuesta preparada. Las que van contra las fuentes
 * reales llevan la etiqueta @fuentes-reales y se corren aparte, porque en el
 * pipeline no hay internet para los catalogos externos.
 */
export default defineConfig({
  testDir: './tests/e2e',
  timeout: 60_000,
  expect: { timeout: 15_000 },
  fullyParallel: false,
  workers: 1,
  reporter: [['list'], ['html', { outputFolder: 'evidencia/e2e/report', open: 'never' }]],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:4200',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
    video: 'off',
    locale: 'es-AR',
  },
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
  ],
});
