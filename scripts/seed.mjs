#!/usr/bin/env node
/**
 * Siembra de Open Aleph: las fuentes que consulta el portal y el catalogo propio.
 *
 *   node scripts/seed.mjs [http://localhost:8080]
 *
 * Es idempotente: se puede volver a correr sin duplicar nada.
 * Las fuentes NO vienen con datos falsos del generador (el faker no puede inventar
 * un enum unico), asi que esto es parte del proyecto, no un extra.
 */

const BASE = (process.argv[2] || 'http://localhost:8080').replace(/\/$/, '');
const USER = process.env.SEED_USER || 'admin';
const PASS = process.env.SEED_PASS || 'admin';

const log = (...a) => console.log(...a);

/* ------------------------------------------------------------------ helpers */

async function api(path, { method = 'GET', body, token } = {}) {
  const res = await fetch(`${BASE}${path}`, {
    method,
    headers: {
      ...(body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!res.ok) {
    const text = await res.text().catch(() => '');
    throw new Error(`${method} ${path} -> ${res.status} ${text.slice(0, 200)}`);
  }
  if (res.status === 204) return null;
  const type = res.headers.get('content-type') || '';
  return type.includes('json') ? res.json() : res.text();
}

/** Normaliza un texto para poder comparar obras: sin tildes, sin puntuacion, sin palabras vacias. */
const STOPWORDS = new Set(['el', 'la', 'los', 'las', 'un', 'una', 'unos', 'unas', 'de', 'del', 'y', 'e', 'the', 'of', 'a', 'an']);
export function normalize(text) {
  return String(text || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((w) => w && !STOPWORDS.has(w))
    .join(' ');
}

/* -------------------------------------------------------------------- datos */

const FUENTES = [
  {
    nombre: 'Open Library',
    tipo: 'OPEN_LIBRARY',
    apiUrl: 'https://openlibrary.org',
    activa: true,
    timeoutMs: 30000,
  },
  {
    nombre: 'Apple Books',
    tipo: 'APPLE_BOOKS',
    apiUrl: 'https://itunes.apple.com',
    activa: true,
    timeoutMs: 30000,
  },
  {
    nombre: 'Internet Archive',
    tipo: 'INTERNET_ARCHIVE',
    apiUrl: 'https://archive.org',
    activa: true,
    timeoutMs: 30000,
  },
  {
    // La biblioteca propia: no se llama por HTTP, por eso no tiene apiUrl ni timeout.
    nombre: 'Open Aleph (catalogo propio)',
    tipo: 'OPEN_ALEPH',
    apiUrl: null,
    activa: true,
    timeoutMs: null,
  },
];

const AUTORES = [
  { nombre: 'Fiódor Dostoievski', anioNacimiento: 1821, anioFallecimiento: 1881 },
  { nombre: 'Lev Tolstoi', anioNacimiento: 1828, anioFallecimiento: 1910 },
];

const OBRAS = [
  {
    titulo: 'Noches blancas',
    anioOriginal: 1849,
    sinopsis:
      'En San Petersburgo, un joven desconocido se encuentra con Nastasia Filippovna y vive con ella una historia de amor imposible y un final devastador.',
    portadaUrl: 'https://archive.org/download/nochesblancas_2509_librivox/__ia_thumb.jpg',
    autor: 'Fiódor Dostoievski',
    edicion: {
      isbn: '9788491050659',
      editorial: 'Gutenberg',
      anioEdicion: 2017,
      paginas: 210,
      idioma: 'ES',
      idRemoto: 'nochesblancas_2509_librivox',
      enlaceLectura: 'https://archive.org/download/nochesblancas_2509_librivox/noches_2509.pdf',
      formatoLectura: 'PDF',
      tipoFuente: 'OPEN_ALEPH',
      codigoBarras: 'AL-0001',
      ubicacion: 'Estante A1',
    },
  },
  {
    titulo: 'Crimen y castigo',
    anioOriginal: 1866,
    sinopsis:
      'Rodion Raskólnikov comete un crimen y lleva dentro laarefacción de haberlo hecho bien; laaventura de su penalty es la de entender por que no lo fue.',
    portadaUrl: 'https://archive.org/download/crimen-y-castigo-fedor-dostoiewski/__ia_thumb.jpg',
    autor: 'Fiódor Dostoievski',
    edicion: {
      isbn: '9788491050642',
      editorial: 'Gutenberg',
      anioEdicion: 2017,
      paginas: 671,
      idioma: 'ES',
      idRemoto: 'crimen-y-castigo-fedor-dostoiewski',
      enlaceLectura:
        'https://archive.org/download/crimen-y-castigo-fedor-dostoiewski/Crimen%20y%20castigo%20-%20Fedor%20Dostoiewski.pdf',
      formatoLectura: 'PDF',
      tipoFuente: 'OPEN_ALEPH',
      codigoBarras: 'AL-0002',
      ubicacion: 'Estante A1',
    },
  },
  {
    titulo: 'La guerra y la paz',
    anioOriginal: 1869,
    sinopsis: 'La invasion napoleonica como telon de una familia rusa y de sus decisiones.',
    portadaUrl: 'https://www.gutenberg.org/cache/epub/2600/pg2600.cover.medium.jpg',
    autor: 'Lev Tolstoi',
    edicion: {
      isbn: '9788491050666',
      editorial: 'Gutenberg',
      anioEdicion: 2017,
      paginas: 1225,
      idioma: 'ES',
      idRemoto: 'warandpeace01tols',
      enlaceLectura: 'https://www.gutenberg.org/cache/epub/2600/pg2600-images.html',
      formatoLectura: 'HTML',
      tipoFuente: 'OPEN_ALEPH',
      codigoBarras: 'AL-0003',
      ubicacion: 'Estante B1',
    },
  },
];

/* ------------------------------------------------------------------- script */

async function main() {
  const auth = await api('/api/authenticate', {
    method: 'POST',
    body: { username: USER, password: PASS },
  });
  const token = auth.id_token;
  log(`Autenticado como ${USER}`);

  // --- limpiar los datos falsos del generador --------------------------------
  // OJO: el orden importa. Se borran de hijos a padres porque las claves
  // foraneas apuntan hacia arriba: si borro una fuente antes que sus
  // ediciones, quedan filas colgando y la API de editions responde 500
  // ("Entity Fuente with identifier value 20 does not exist").
  //
  // OJO 2: los paths usan el plural en ingles que genera JHipster
  // (/api/autors, /api/edicions, /api/ejemplars, /api/resultado-de-consultas).
  const ORDEN = [
    'resultado-de-consultas',
    'prestamos',
    'ejemplars',
    'edicions',
    'obras',
    'consultas',
    'fuentes',
    'autors',
  ];
  for (const recurso of ORDEN) {
    let items = [];
    try {
      items = await api(`/api/${recurso}?size=500`, { token });
    } catch (e) {
      log(`  (${recurso}: no se pudo listar -> ${e.message.slice(0, 60)})`);
      continue;
    }
    const arr = Array.isArray(items) ? items : items.content || [];
    for (const item of arr) {
      await api(`/api/${recurso}/${item.id}`, { method: 'DELETE', token });
    }
    if (arr.length) log(`Limpios ${arr.length} registros falsos de ${recurso}`);
  }

  // --- fuentes ---------------------------------------------------------------
  const fuentesExistentes = await api('/api/fuentes?size=100', { token });
  for (const f of fuentesExistentes) {
    await api(`/api/fuentes/${f.id}`, { method: 'DELETE', token });
  }
  const fuentes = {};
  for (const f of FUENTES) {
    const creada = await api('/api/fuentes', { method: 'POST', body: f, token });
    fuentes[f.tipo] = creada;
    log(`Fuente #${creada.id}  ${creada.nombre} (${creada.tipo})`);
  }

  // --- autores ---------------------------------------------------------------
  const autores = {};
  for (const a of AUTORES) {
    const creado = await api('/api/autors', {
      method: 'POST',
      body: { ...a, nombreNormalizado: normalize(a.nombre) },
      token,
    });
    autores[a.nombre] = creado;
    log(`Autor #${creado.id}  ${creado.nombre}`);
  }

  // --- obras, ediciones y ejemplares del catalogo propio --------------------
  for (const o of OBRAS) {
    const obra = await api('/api/obras', {
      method: 'POST',
      body: {
        titulo: o.titulo,
        tituloNormalizado: normalize(o.titulo),
        anioOriginal: o.anioOriginal,
        sinopsis: o.sinopsis,
        portadaUrl: o.portadaUrl,
        autors: [{ id: autores[o.autor].id }],
      },
      token,
    });
    const ed = o.edicion;
    const edicion = await api('/api/edicions', {
      method: 'POST',
      body: {
        isbn: ed.isbn,
        editorial: ed.editorial,
        anioEdicion: ed.anioEdicion,
        paginas: ed.paginas,
        idioma: ed.idioma,
        idRemoto: ed.idRemoto,
        enlaceLectura: ed.enlaceLectura,
        formatoLectura: ed.formatoLectura,
        obra: { id: obra.id },
        fuente: { id: fuentes[ed.tipoFuente].id },
      },
      token,
    });
    await api('/api/ejemplars', {
      method: 'POST',
      body: {
        codigoBarras: ed.codigoBarras,
        estado: 'DISPONIBLE',
        ubicacion: ed.ubicacion,
        edicion: { id: edicion.id },
      },
      token,
    });
    log(`Obra #${obra.id} "${obra.titulo}" · edicion #${edicion.id} · 1 ejemplar`);
  }

  log('\nSiembra completa. Proximo paso: probar la busqueda federada.');
}

main().catch((e) => {
  console.error('ERROR:', e.message);
  process.exit(1);
});
