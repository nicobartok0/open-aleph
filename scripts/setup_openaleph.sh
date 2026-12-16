#!/usr/bin/env bash
#
# Prepara el entorno de Open Aleph dentro del dev container.
#
#   ./scripts/setup_openaleph.sh
#
# Levanta, en este orden y en este orden solamente:
#   1. el docker interno (el que corre postgres, la app y el stack de ELK)
#   2. postgres
#   3. la aplicacion (el jar) con el perfil dev,elk
#   4. el front (dev server de Angular)
#   5. el stack de ELK
#   6. el catalogo sembrado
#
# Es idempotente: se puede volver a correr sin romper nada. Cada paso dice que
# hace y como se comprueba.

set -uo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$RAIZ"

VERDE='\033[0;32m'
AMARILLO='\033[0;33m'
ROJO='\033[0;31m'
SIN='\033[0m'

paso() { echo -e "${VERDE}==>${SIN} $*"; }
aviso() { echo -e "${AMARILLO}    $*${SIN}"; }
error() { echo -e "${ROJO}    ERROR: $*${SIN}"; }

esperar() {
  # esperar <segundos> <url> <etiqueta>
  local segundos="$1" url="$2" etiqueta="$3" i=0
  while [ $i -lt "$segundos" ]; do
    if curl -fsS -o /dev/null --max-time 4 "$url" 2>/dev/null; then
      echo -e "${VERDE}    listo${SIN}"
      return 0
    fi
    sleep 5
    i=$((i + 5))
  done
  error "$etiqueta no respondio en $url"
  return 1
}

# ---------------------------------------------------------------------------
# 1. el docker interno
# ---------------------------------------------------------------------------
paso "Docker interno"
if pgrep -x dockerd > /dev/null 2>&1; then
  aviso "ya estaba corriendo"
else
  if [ ! -S /var/run/docker.sock ]; then
    sudo nohup dockerd --host=unix:///var/run/docker.sock > /tmp/dockerd.log 2>&1 < /dev/null &
    sleep 8
  fi
  if pgrep -x dockerd > /dev/null 2>&1; then
    aviso "arrancado"
  else
    error "no arranco (mira /tmp/dockerd.log)"
  fi
fi
sudo chmod 666 /var/run/docker.sock 2>/dev/null || true

# ---------------------------------------------------------------------------
# 2. postgres
# ---------------------------------------------------------------------------
paso "Postgres"
docker compose -f src/main/docker/postgresql.yml up -d
esperar 120 "http://localhost:5432" "postgres" > /dev/null 2>&1 || true
if docker ps --format '{{.Names}} {{.Status}}' | grep -q "openaleph-postgresql-1.*healthy"; then
  aviso "healthy"
else
  aviso "levantando (puede tardar un poco en quedar healthy)"
fi

# ---------------------------------------------------------------------------
# 3. la aplicacion
# ---------------------------------------------------------------------------
paso "Aplicacion (Spring Boot, puerto 8080)"
if [ ! -f target/open-aleph-0.0.1-SNAPSHOT.jar ]; then
  aviso "empaquetando (la primera vez tarda unos minutos)"
  ./mvnw -ntp package -DskipTests -Dskip.installnodenpm -Dskip.npm
fi
if curl -fsS -o /dev/null --max-time 4 http://localhost:8080/management/health 2>/dev/null; then
  aviso "ya estaba corriendo"
else
  nohup java -jar target/open-aleph-0.0.1-SNAPSHOT.jar \
    --spring.profiles.active=dev,elk > /tmp/app.log 2>&1 &
  esperar 180 "http://localhost:8080/management/health" "la aplicacion"
fi

# ---------------------------------------------------------------------------
# 4. el front
# ---------------------------------------------------------------------------
paso "Front (Angular, puerto 4200)"
if [ ! -d node_modules ]; then
  aviso "instalando dependencias (--legacy-peer-deps es necesario)"
  npm install --legacy-peer-deps
fi
if curl -fsS -o /dev/null --max-time 4 http://localhost:4200/ 2>/dev/null; then
  aviso "ya estaba corriendo"
else
  nohup npm start > /tmp/ng.log 2>&1 &
  esperar 240 "http://localhost:4200/" "el front"
fi

# ---------------------------------------------------------------------------
# 5. el stack de ELK
# ---------------------------------------------------------------------------
paso "ELK (elasticsearch 9200, logstash 5000, kibana 5601)"
docker compose -f src/main/docker/elk.yml up -d
esperar 180 "http://localhost:9200" "elasticsearch" > /dev/null 2>&1 || true
aviso "kibana tarda unos 40 segundos mas en levantar"

# ---------------------------------------------------------------------------
# 6. el catalogo
# ---------------------------------------------------------------------------
paso "Catalogo (fuentes y obras propias)"
node scripts/seed.mjs

echo
echo -e "${VERDE}Entorno listo.${SIN}"
echo "  app    http://localhost:8080"
echo "  front  http://localhost:4200/catalogo   (admin / admin)"
echo "  kibana http://localhost:5601             (admin / admin)"
echo
echo "  logs de la app:  tail -f /tmp/app.log"
echo "  logs de kibana: docker logs -f openaleph-logstash"
