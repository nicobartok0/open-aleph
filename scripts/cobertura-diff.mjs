#!/usr/bin/env node

/**
 * Gate de cobertura: mide la cobertura SOLO de las lineas que cambiaron, no la
 * del proyecto entero.
 *
 * Por que: una cobertura del 85 % del proyecto dice muy poco sobre un cambio
 * de hoy. Si las 40 lineas que escribi hoy no tienen tests, el 85 % sigue
 * siendo 85 % y el merge no dice nada. Este script mira el diff contra la
 * rama base, cruza las lineas tocadas con el reporte de JaCoCo y exige que
 * al menos el 80 % de ese codigo nuevo este cubierto.
 *
 * Como se usa:
 *   node scripts/cobertura-diff.mjs --base origin/main --min 80
 *
 * Salida: una tabla por archivo y el total. Sale con codigo 1 si el total no
 * llega al minimo (y el pipeline se pone rojo).
 */

import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';

const argumentos = process.argv.slice(2);

function opcion(nombre, porDefecto) {
  const posicion = argumentos.indexOf('--' + nombre);
  return posicion >= 0 && argumentos[posicion + 1] ? argumentos[posicion + 1] : porDefecto;
}

const base = opcion('base', 'origin/main');
const reporte = opcion('report', 'target/site/jacoco/jacoco.xml');
const minimo = Number(opcion('min', '80'));

/** Las lineas de codigo principal que cambiaron, por archivo. */
function lineasCambiadas() {
  let diff;
  try {
    diff = execFileSync('git', ['diff', '--unified=0', `${base}...HEAD`, '--', 'src/main/java'], {
      encoding: 'utf8',
      maxBuffer: 64 * 1024 * 1024,
    });
  } catch (error) {
    console.error(`No se pudo comparar con ${base}: ${error.message}`);
    console.error('Revisar que la rama base exista en el clon (fetch-depth: 0 en el checkout).');
    process.exit(1);
  }

  const cambios = new Map();
  let archivo = null;

  for (const linea of diff.split('\n')) {
    if (linea.startsWith('+++ ')) {
      const ruta = linea.slice(4).split('\t')[0].trim();
      archivo = ruta === '/dev/null' ? null : ruta.replace(/^b\//, '');
      continue;
    }
    const hunk = /^@@ -\d+(?:,\d+)? \+(\d+)(?:,(\d+))? @@/.exec(linea);
    if (hunk && archivo) {
      const desde = Number(hunk[1]);
      const cantidad = hunk[2] === undefined ? 1 : Number(hunk[2]);
      if (cantidad === 0) {
        continue;
      }
      const lineas = cambios.get(archivo) ?? new Set();
      for (let i = 0; i < cantidad; i += 1) {
        lineas.add(desde + i);
      }
      cambios.set(archivo, lineas);
    }
  }
  return cambios;
}

/** Las lineas cubiertas del reporte de JaCoCo, por archivo. */
function lineasCubiertas() {
  let xml;
  try {
    xml = readFileSync(reporte, 'utf8');
  } catch {
    console.error(`No se encuentra el reporte de cobertura en ${reporte}`);
    console.error('Hay que correr los tests antes (el pipeline los corre y despues usa este reporte).');
    process.exit(1);
  }

  const cobertura = new Map();

  for (const paquete of xml.matchAll(/<package\s+name="([^"]+)"[^>]*>([\s\S]*?)<\/package>/g)) {
    const rutaPaquete = `src/main/java/${paquete[1]}`;
    for (const archivo of paquete[2].matchAll(/<sourcefile\s+name="([^"]+)"[^>]*>([\s\S]*?)<\/sourcefile>/g)) {
      const porLinea = new Map();
      for (const linea of archivo[2].matchAll(/<line\b([^>]*?)\/>/g)) {
        const atributos = linea[1];
        const numero = /nr="(\d+)"/.exec(atributos);
        const ejecutadas = /ci="(\d+)"/.exec(atributos);
        if (!numero || !ejecutadas) {
          continue;
        }
        porLinea.set(Number(numero[1]), Number(ejecutadas[1]) > 0);
      }
      cobertura.set(`${rutaPaquete}/${archivo[1]}`, porLinea);
    }
  }
  return cobertura;
}

const cambios = lineasCambiadas();
const cobertura = lineasCubiertas();

if (cambios.size === 0) {
  console.log('No cambio codigo del backend: no hay nada que medir.');
  process.exit(0);
}

let cubiertas = 0;
let total = 0;
const filas = [];

for (const [archivo, lineasNuevas] of [...cambios].sort()) {
  const porLinea = cobertura.get(archivo);
  let cubiertasArchivo = 0;
  let totalArchivo = 0;

  if (!porLinea) {
    // El archivo no aparece en el reporte: ningun test lo ejecuta.
    totalArchivo = lineasNuevas.size;
  } else {
    for (const numero of lineasNuevas) {
      if (!porLinea.has(numero)) {
        // Linea sin codigo (comentario o vacia): no cuenta.
        continue;
      }
      totalArchivo += 1;
      if (porLinea.get(numero)) {
        cubiertasArchivo += 1;
      }
    }
  }

  cubiertas += cubiertasArchivo;
  total += totalArchivo;
  const porcentaje = totalArchivo === 0 ? 100 : Math.round((cubiertasArchivo / totalArchivo) * 100);
  filas.push({ archivo, cubiertas: cubiertasArchivo, total: totalArchivo, porcentaje });
}

console.log(`Cobertura de lo nuevo contra ${base}:`);
console.log('');
for (const fila of filas) {
  const marca = fila.total === 0 ? '  ' : fila.porcentaje >= minimo ? 'OK' : '!!';
  console.log(
    `  ${marca} ${String(fila.porcentaje).padStart(3)}%  ${fila.cubiertas}/${fila.total}  ${fila.archivo.replace('src/main/java/ar/edu/um/isa/openaleph/', '')}`,
  );
}
console.log('');

const porcentajeTotal = total === 0 ? 100 : Math.round((cubiertas / total) * 100);
console.log(`Total: ${porcentajeTotal}% de las lineas nuevas cubiertas (se pide ${minimo}%)`);

if (porcentajeTotal < minimo) {
  console.error('');
  console.error(`El gate de cobertura NO se cumple: ${porcentajeTotal}% < ${minimo}%.`);
  console.error('Hay que cubrir el codigo nuevo o dejar de cambiarlo.');
  process.exit(1);
}
