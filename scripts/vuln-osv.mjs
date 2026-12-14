#!/usr/bin/env node

/**
 * Gate de vulnerabilidades del backend.
 *
 * OSV-Scanner devuelve un JSON con las vulnerabilidades que encuentra en el
 * pom.xml. Este script las ordena por severidad y se pone rojo si hay alguna
 * alta o critica.
 *
 *   node scripts/vuln-osv.mjs target/osv.json
 *
 * La severidad sale del vector CVSS que trae cada aviso: se miran las tres
 * metricas de impacto (confidencialidad, integridad y disponibilidad). Si
 * alguna es "H" (high), el aviso es alto; si alguna es "C" (critical), es
 * critico.
 */

import { readFileSync } from 'node:fs';

const archivo = process.argv[2] ?? 'target/osv.json';

let informe;
try {
  informe = JSON.parse(readFileSync(archivo, 'utf8'));
} catch (error) {
  console.error(`No se pudo leer el informe de OSV en ${archivo}: ${error.message}`);
  process.exit(1);
}

/** La severidad de un aviso, segun su vector CVSS. */
function severidad(vulnerabilidad) {
  const vectores = (vulnerabilidad.severity ?? [])
    .map(entrada => entrada.score)
    .filter(score => typeof score === 'string' && score.startsWith('CVSS:'));

  if (vectores.length === 0) {
    // Sin CVSS no se puede ordenar: se cuenta como media, no bloquea.
    return { nivel: 'MEDIUM', motivo: 'sin severidad CVSS' };
  }

  let peor = 'LOW';
  for (const vector of vectores) {
    const metricas = Object.fromEntries(
      vector
        .split('/')
        .slice(1)
        .map(parte => parte.split(':'))
        .filter(par => par.length === 2),
    );
    const impactos = [metricas.C, metricas.I, metricas.A].filter(Boolean);
    if (impactos.includes('C')) {
      peor = 'CRITICAL';
    } else if (impactos.includes('H') && peor !== 'CRITICAL') {
      peor = 'HIGH';
    } else if (impactos.includes('L') && peor === 'LOW') {
      peor = 'MEDIUM';
    }
  }
  return { nivel: peor, motivo: vectores[0] };
}

const encontradas = [];
for (const resultado of informe.results ?? []) {
  for (const paquete of resultado.packages ?? []) {
    for (const vulnerabilidad of paquete.vulnerabilities ?? []) {
      encontradas.push({
        paquete: `${paquete.package?.name ?? '?'} ${paquete.package?.version ?? ''}`.trim(),
        id: vulnerabilidad.id,
        resumen: (vulnerabilidad.summary ?? '').slice(0, 90),
        ...severidad(vulnerabilidad),
      });
    }
  }
}

if (encontradas.length === 0) {
  console.log('Sin vulnerabilidades conocidas en las dependencias del backend.');
  process.exit(0);
}

console.log(`OSV-Scanner encontro ${encontradas.length} avisos en el backend:`);
console.log('');
const orden = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, LOW: 3 };
encontradas
  .sort((a, b) => orden[a.nivel] - orden[b.nivel])
  .forEach(aviso => {
    console.log(`  [${aviso.nivel.padEnd(8)}] ${aviso.paquete}`);
    console.log(`             ${aviso.id}  ${aviso.resumen}`);
  });
console.log('');

const bloqueantes = encontradas.filter(aviso => aviso.nivel === 'HIGH' || aviso.nivel === 'CRITICAL');
if (bloqueantes.length > 0) {
  console.error(`El gate de seguridad NO se cumple: ${bloqueantes.length} avisos altos o criticos.`);
  console.error('Hay que subir la version de la dependencia afectada.');
  process.exit(1);
}
console.log('Ningun aviso alto ni critico: el gate de seguridad se cumple.');
