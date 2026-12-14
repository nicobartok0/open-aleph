#!/usr/bin/env node
/**
 * PRUEBA DE FUEGO · que devuelve cada fuente y como se normaliza.
 *
 *   node scripts/prueba-fuego.mjs [termino] [http://localhost:8080]
 *
 * Consulta las 4 fuentes (3 externas + el catalogo propio) con un mismo termino y
 * muestra, lado a lado:
 *   1. lo CRUDO que devuelve cada fuente
 *   2. lo NORMALIZADO (la clave con la que se decide si son la misma obra)
 *   3. que obras se FUSIONARIAN entre si
 *   4. que pares NO se fusionarian (mismo titulo, autor distinto)
 *
 * Es la prueba que hay que hacer antes de escribir la spec: sin ver los datos
 * reales, la spec se escribe sobre suposiciones.
 */

const TERMINO = process.argv[2] || 'noches blancas';
const BASE = (process.argv[3] || 'http://localhost:8080').replace(/\/$/, '');
const UA = 'OpenAleph/1.0 (tp3-ingenieria-de-software-aplicada)';

const STOPWORDS = new Set([
  'el',
  'la',
  'los',
  'las',
  'un',
  'una',
  'unos',
  'unas',
  'de',
  'del',
  'y',
  'e',
  'the',
  'of',
  'a',
  'an',
  'le',
  'les',
]);

/** Normaliza un texto: minusculas, sin tildes, sin puntuacion, sin palabras vacias. */
export function normalize(text) {
  return String(text || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter(w => w && !STOPWORDS.has(w))
    .join(' ');
}

/** Normaliza un autor: deja el ULTIMO token (apellido) + la inicial del nombre. */
export function normalizeAutor(text) {
  const limpio = String(text || '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z\s]/g, ' ')
    .split(/\s+/)
    .filter(Boolean);
  if (limpio.length === 0) return '';
  if (limpio.length === 1) return limpio[0].toLowerCase();
  const apellido = limpio[limpio.length - 1].toLowerCase();
  const inicial = limpio[0][0].toLowerCase();
  return `${apellido},${inicial}`;
}

const pad = (s, n) =>
  String(s ?? '')
    .padEnd(n)
    .slice(0, n);

async function getJson(url, headers = {}) {
  const res = await fetch(url, { headers: { 'User-Agent': UA, ...headers } });
  if (!res.ok) throw new Error(`${res.status} ${res.statusText} :: ${url}`);
  return res.json();
}

/* ------------------------------------------------------------- adaptadores */

async function openLibrary(termino) {
  const url = `https://openlibrary.org/search.json?q=${encodeURIComponent(termino)}&limit=10&fields=title,author_name,first_publish_year,key,edition_key,isbn`;
  const data = await getJson(url);
  return (data.docs || []).map(d => ({
    fuente: 'Open Library',
    id: d.key,
    titulo: d.title,
    autor: (d.author_name || []).join(' / '),
    anio: d.first_publish_year,
    extra: `ediciones: ${(d.edition_key || []).length}`,
  }));
}

async function appleBooks(termino) {
  const url = `https://itunes.apple.com/search?term=${encodeURIComponent(termino)}&media=ebook&limit=10`;
  const data = await getJson(url);
  return (data.results || []).map(r => ({
    fuente: 'Apple Books',
    id: r.trackId,
    titulo: r.trackName,
    autor: r.artistName,
    anio: r.releaseDate ? String(r.releaseDate).slice(0, 4) : '',
    extra: `precio: ${r.formattedPrice ?? '-'} · ${(r.genres || []).slice(0, 2).join(', ')}`,
  }));
}

async function internetArchive(termino) {
  const url =
    `https://archive.org/advancedsearch.php?q=${encodeURIComponent(`title:("${termino}") OR "${termino}"`)}` +
    `&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=year&fl[]=mediatype&rows=10&output=json`;
  const data = await getJson(url);
  return (data.response?.docs || []).map(d => ({
    fuente: 'Internet Archive',
    id: d.identifier,
    titulo: d.title,
    autor: d.creator,
    anio: d.year,
    extra: d.mediatype,
  }));
}

async function catalogoPropio(termino) {
  const res = await fetch(`${BASE}/api/authenticate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: process.env.SEED_USER || 'admin', password: process.env.SEED_PASS || 'admin' }),
  });
  if (!res.ok) return [];
  const token = (await res.json()).id_token;
  const obras = await (await fetch(`${BASE}/api/obras?size=50`, { headers: { Authorization: `Bearer ${token}` } })).json();
  const lista = Array.isArray(obras) ? obras : obras.content || [];
  const t = normalize(termino);
  return lista
    .filter(
      o =>
        normalize(o.titulo).includes(t) ||
        normalize(o.titulo)
          .split(' ')
          .some(w => w.length > 3 && t.includes(w)),
    )
    .map(o => ({
      fuente: 'Open Aleph (propio)',
      id: `obra:${o.id}`,
      titulo: o.titulo,
      autor: (o.autors || []).map(a => a.nombre).join(' / '),
      anio: o.anioOriginal,
      extra: 'nuestra biblioteca',
    }));
}

/* ------------------------------------------------------------------ informe */

const FUENTES = [
  ['Open Library', openLibrary],
  ['Apple Books', appleBooks],
  ['Internet Archive', internetArchive],
  ['Open Aleph (propio)', catalogoPropio],
];

(async () => {
  console.log(`\n=== PRUEBA DE FUEGO ·termino: "${TERMINO}" ===\n`);

  let todos = [];
  for (const [nombre, fn] of FUENTES) {
    let items;
    try {
      items = await fn(TERMINO);
    } catch (e) {
      console.log(`  ${nombre}: ERROR ${e.message}`);
      continue;
    }
    console.log(`--- ${nombre} (${items.length} resultados crudos) ---`);
    for (const it of items) {
      const clave = `${normalize(it.titulo)}||${normalizeAutor(it.autor)}`;
      console.log(`  ${pad(it.titulo, 46)} | ${pad(it.autor, 24)} | ${pad(it.anio, 6)} | ${pad(it.extra, 22)}`);
      console.log(`  ${' '.repeat(46)} | clave: ${clave}`);
    }
    console.log('');
    todos = todos.concat(items);
  }

  // --- agrupacion por clave normalizada ---
  const grupos = new Map();
  for (const it of todos) {
    const clave = `${normalize(it.titulo)}||${normalizeAutor(it.autor)}`;
    if (!grupos.has(clave)) grupos.set(clave, []);
    grupos.get(clave).push(it);
  }
  console.log('=== GRUPOS POR CLAVE NORMALIZADA (lo que se fusiona) ===');
  let fuse = 0;
  for (const [clave, items] of grupos) {
    const fuentes = new Set(items.map(i => i.fuente));
    if (fuentes.size > 1) {
      fuse++;
      console.log(`  FUSIONAN (${items.length} resultados, ${fuentes.size} fuentes):`);
      for (const i of items) console.log(`      - [${i.fuente}] ${i.titulo} (${i.autor})`);
      console.log(`      clave: ${clave}`);
    }
  }
  if (!fuse) console.log('  (ningun grupo cruza fuentes)');

  // --- mismo titulo normalizado, autor distinto ---
  console.log('\n=== MISMO TITULO NORMALIZADO, AUTOR DISTINTO (NO se fusionan) ===');
  const porTitulo = new Map();
  for (const it of todos) {
    const t = normalize(it.titulo);
    if (!porTitulo.has(t)) porTitulo.set(t, []);
    porTitulo.get(t).push(it);
  }
  let cerca = 0;
  for (const [titulo, items] of porTitulo) {
    const autores = new Set(items.map(i => normalizeAutor(i.autor)));
    if (autores.size > 1) {
      cerca++;
      console.log(`  titulo: "${titulo}" con autores distintos:`);
      for (const i of items) console.log(`      - [${i.fuente}] ${i.titulo} | ${i.autor} | clave autor: ${normalizeAutor(i.autor)}`);
    }
  }
  if (!cerca) console.log('  (ninguno)');

  console.log(`\n=== RESUMEN: ${todos.length} resultados crudos, ${grupos.size} obras unicas, ${fuse} fusiones entre fuentes ===\n`);
})();
