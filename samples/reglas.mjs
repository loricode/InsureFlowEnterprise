// Cruza las reglas de docs/requisitos.md con las pruebas que las comprueban (@Tag) y con todo lo que las cita.
// Uso: node samples/reglas.mjs      (no necesita Docker ni arrancar nada: solo lee archivos)
// Termina con error si alguien cita una regla que no existe. No ejecuta las pruebas: de eso se encarga ./mvnw verify.
import { readFileSync, readdirSync, statSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { join, relative } from 'node:path';

const RAIZ = fileURLToPath(new URL('..', import.meta.url));
const DONDE_SE_CITAN = ['docs', 'database', 'backend/src', 'frontend/src', 'samples', 'CLAUDE.md', 'README.md'];
const requisitos = readFileSync(join(RAIZ, 'docs/requisitos.md'), 'utf8');

// Las reglas se definen una sola vez, en una tabla:  | **T1** | Texto | 03 |
const reglas = new Map([...requisitos.matchAll(/^\| \*\*([TFA]\d+)\*\* \| (.+?) \| (\d\d) \|\s*$/gm)]
  .map(([, codigo, texto, modulo]) => [codigo, { texto, modulo, activas: 0, pendientes: 0 }]));
const preguntas = new Set([...requisitos.matchAll(/^\| (P\d+) \|/gm)].map((m) => m[1]));
if (!reglas.size) { console.error('No encuentro ninguna regla en docs/requisitos.md'); process.exit(2); }

const archivos = (ruta) => statSync(ruta).isDirectory() ? readdirSync(ruta).flatMap((n) => archivos(join(ruta, n))) : [ruta];
const inventadas = [];
for (const archivo of DONDE_SE_CITAN.flatMap((d) => archivos(join(RAIZ, d)))) {
  if (!/\.(md|java|sql|ts|html|mjs|yml)$/.test(archivo)) continue;
  const texto = readFileSync(archivo, 'utf8');
  texto.split(/\r?\n/).forEach((linea, i) => {
    for (const [codigo] of linea.matchAll(/\b[TFAP]\d+\b/g)) {
      if (!reglas.has(codigo) && !preguntas.has(codigo)) inventadas.push(`${codigo}  ${relative(RAIZ, archivo).replaceAll('\\', '/')}:${i + 1}`);
    }
  });
  // En JUnit, las anotaciones de un método van pegadas a él: cada bloque termina en la primera línea que no es anotación
  for (const [bloque] of texto.matchAll(/(?:^[ \t]*@.*\r?\n)+/gm)) {
    if (!/@(Test|ParameterizedTest)\b/.test(bloque)) continue;
    for (const [, codigo] of bloque.matchAll(/@Tag\("(\w+)"\)/g)) {
      const regla = reglas.get(codigo);
      if (regla) regla[bloque.includes('@Disabled') ? 'pendientes' : 'activas']++;
    }
  }
}

const grupos = { probadas: [], 'a medias': [], pendientes: [], 'sin prueba': [] };
for (const [codigo, r] of reglas) {
  const grupo = r.activas ? (r.pendientes ? 'a medias' : 'probadas') : r.pendientes ? 'pendientes' : 'sin prueba';
  grupos[grupo].push(`${codigo} (${r.modulo})`);
}
console.log(`${reglas.size} reglas · entre paréntesis, el módulo que la construye\n`);
for (const [nombre, lista] of Object.entries(grupos)) console.log(`${nombre.padEnd(11)} ${String(lista.length).padStart(2)}   ${lista.join('  ')}`);

if (inventadas.length) {
  console.error(`\nReglas citadas que no existen:\n  ${inventadas.join('\n  ')}`);
  process.exit(1);
}
console.log('\nNadie cita una regla que no exista');
