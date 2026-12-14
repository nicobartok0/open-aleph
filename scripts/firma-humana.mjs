#!/usr/bin/env node

/**
 * Gate de la firma humana.
 *
 * Un pipeline puede ser automatico; el merge no. Mergear es una decision que
 * toma una persona, y por eso el pipeline no mergea solo.
 *
 * Este script mira dos cosas:
 *
 *  1. Que el commit que se quiere mergear tenga el trailer "Signed-off-by" de
 *     una persona. El trailer es la firma: dice quien se hace cargo. Un bot o
 *     un agente no firma.
 *  2. Que el pull request tenga una revision APROBADA de alguien que no sea
 *     un bot ni el propio autor del pull request.
 *
 * En un push directo a la rama principal no hay pull request ni revision que
 * mirar: en ese caso alcanza con que quien empuja sea una persona y que el
 * commit este firmado.
 */

import { execFileSync } from 'node:child_process';

const evento = process.env.GITHUB_EVENT_NAME ?? 'push';
const numeroPullRequest = process.env.PR_NUMBER ?? '';
const autorPullRequest = process.env.PR_AUTHOR ?? '';
const token = process.env.GITHUB_TOKEN ?? '';
const repositorio = process.env.GITHUB_REPOSITORY ?? '';
const actor = process.env.GITHUB_ACTOR ?? '';

/** Marcas de nombres que son de una maquina y no de una persona. */
const MARCAS_DE_ROBOT = [
  '[bot]',
  'bot',
  'dependabot',
  'renovate',
  'github-actions',
  'agent',
  'agente',
  'copilot',
  'assistant',
  'cursor',
  'claude',
  'chatgpt',
  'opencode',
];

function esRobot(nombre) {
  const enMinusculas = nombre.toLowerCase();
  return MARCAS_DE_ROBOT.some(marca => enMinusculas.includes(marca));
}

function salida(mensaje, codigo) {
  console.log(mensaje);
  process.exit(codigo);
}

/** El trailer de firma del ultimo commit. */
function firmaDelCommit() {
  const mensaje = execFileSync('git', ['log', '-1', '--format=%B'], { encoding: 'utf8' });
  const firmante = mensaje
    .split('\n')
    .map(linea => linea.trim())
    .find(linea => /^signed-off-by:/i.test(linea));
  return firmante ? firmante.replace(/^signed-off-by:\s*/i, '') : null;
}

/** Las revisiones aprobadas de un pull request que no son de un robot. */
async function revisionesHumanas() {
  const respuesta = await fetch(`https://api.github.com/repos/${repositorio}/pulls/${numeroPullRequest}/reviews`, {
    headers: {
      Authorization: `Bearer ${token}`,
      Accept: 'application/vnd.github+json',
      'X-GitHub-Api-Version': '2022-11-28',
    },
  });
  if (!respuesta.ok) {
    throw new Error(`la API de GitHub respondio ${respuesta.status}`);
  }
  const revisiones = await respuesta.json();
  return revisiones.filter(
    revision =>
      revision.state === 'APPROVED' &&
      !esRobot(revision.user.login) &&
      revision.user.login !== autorPullRequest
  );
}

const firma = firmaDelCommit();

console.log('Gate de la firma humana');
console.log(`  evento: ${evento}`);
console.log(`  quien empuja: ${actor || '(sin datos)'}`);
console.log(`  firma del commit: ${firma ?? '(no esta firmado)'}`);
console.log('');

if (!firma) {
  salida('El commit no tiene el trailer "Signed-off-by". Hay que firmarlo (git commit -s).', 1);
}

if (esRobot(firma)) {
  salida(`El commit esta firmado por una maquina (${firma}). El agente no firma: que firme una persona.`, 1);
}

if (evento === 'pull_request') {
  let revisiones;
  try {
    revisiones = await revisionesHumanas();
  } catch (error) {
    salida(`No se pudieron leer las revisiones del pull request: ${error.message}`, 1);
  }
  if (revisiones.length === 0) {
    salida('El pull request no tiene ninguna revision aprobada de una persona. No se puede mergear solo.', 1);
  }
  console.log(`  revisado y aprobado por: ${revisiones.map(revision => revision.user.login).join(', ')}`);
} else {
  if (actor && esRobot(actor)) {
    salida(`El push lo hizo una maquina (${actor}). Un merge tiene que ir firmado por una persona.`, 1);
  }
  console.log('  (push directo a la rama: no hay pull request que revisar)');
}

console.log('');
console.log('La firma humana esta bien.');
