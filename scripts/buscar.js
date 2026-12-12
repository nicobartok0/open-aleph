#!/usr/bin/env node
/**
 * Prueba la busqueda federada contra las fuentes reales.
 *
 *   node scripts/buscar.js "noches blancas"
 *
 * Muestra las obras unificadas y, despues, el streaming evento por evento
 * con los milisegundos en que llega cada una.
 */

const BASE = process.env.BASE_URL || 'http://localhost:8080';
const USER = process.env.SEED_USER || 'admin';
const PASS = process.env.SEED_PASS || 'admin';
const termino = process.argv[2] || 'noches blancas';

(async () => {
  const auth = await fetch(`${BASE}/api/authenticate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: USER, password: PASS }),
  });
  if (!auth.ok) {
    console.error(`No se pudo autenticar (${auth.status}). Esta la app en ${BASE}?`);
    process.exit(1);
  }
  const token = (await auth.json()).id_token;
  const headers = { Authorization: `Bearer ${token}` };

  console.log(`\n=== BUSQUEDA FEDERADA · "${termino}" ===`);
  const t0 = Date.now();
  const res = await fetch(`${BASE}/api/catalogo/busqueda/completa?termino=${encodeURIComponent(termino)}`, { headers });
  const obras = await res.json();
  console.log(`obras unificadas: ${obras.length}   (${Date.now() - t0} ms)`);
  obras.forEach((o) => {
    const fuentes = o.fuentes.map((f) => f.nombre).join(' + ');
    console.log(`  - "${o.titulo}" | ${o.autor} | ${o.anio} | fuentes: ${fuentes}`);
  });

  console.log(`\n=== STREAMING (SSE) ===`);
  const sse = await fetch(`${BASE}/api/catalogo/busqueda?termino=${encodeURIComponent(termino)}`, { headers });
  console.log(`content-type: ${sse.headers.get('content-type')}`);
  const reader = sse.body.getReader();
  const decoder = new TextDecoder();
  let buffer = '';
  let eventos = 0;
  const t1 = Date.now();
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    buffer += decoder.decode(value, { stream: true });
    let corte;
    while ((corte = buffer.indexOf('\n\n')) !== -1) {
      const bloque = buffer.slice(0, corte);
      buffer = buffer.slice(corte + 2);
      if (!bloque.trim()) continue;
      eventos++;
      const datos = bloque
        .split('\n')
        .filter((l) => l.startsWith('data:'))
        .map((l) => l.slice(5).trim())
        .join('');
      const obra = JSON.parse(datos);
      const fuentes = obra.fuentes.map((f) => f.nombre).join('+');
      console.log(`  [${String(Date.now() - t1).padStart(5)} ms] evento ${eventos}: "${obra.titulo}" (${fuentes})`);
    }
  }
  console.log(`eventos recibidos: ${eventos}   (${Date.now() - t1} ms en total)`);
})();
