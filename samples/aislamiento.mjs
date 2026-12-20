// Intenta mezclar dos organizaciones directamente en MySQL, sin pasar por Java, y enseña qué responde la base.
// Uso: node samples/aislamiento.mjs      (necesita la infraestructura y haber arrancado la API una vez)
// Cada intento va dentro de una transacción que se deshace: no deja nada escrito, ni siquiera si el intento funciona.
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const A = 'a0000000-0000-0000-0000-000000000001';
const B = 'b0000000-0000-0000-0000-000000000001';
const ABC_EN_A = 'a0000000-0000-0000-0000-0000000000e1';
const ABC_EN_B = 'b0000000-0000-0000-0000-0000000000e1';
const ANA = 'a0000000-0000-0000-0000-0000000000f1';
const BRUNO = 'b0000000-0000-0000-0000-0000000000f1';

function mysql(sql) {
  const r = spawnSync('docker', ['compose', 'exec', '-T', '-e', `MYSQL_PWD=${process.env.MYSQL_PASSWORD ?? 'insureflow_dev'}`, 'mysql',
    'mysql', '-u', 'insureflow', '--default-character-set=utf8mb4', '--batch', '--skip-column-names', 'insureflow'],
  { input: sql, encoding: 'utf8', cwd: fileURLToPath(new URL('..', import.meta.url)) });
  if (r.error) throw r.error;
  return { ok: r.status === 0, salida: r.stdout.trim(), error: r.stderr.trim() };
}

const relaciones = mysql(`SELECT t.name, te.display_name, te.status FROM tenant_entities te
  JOIN tenants t ON t.id = te.tenant_id ORDER BY 1, 2`);
if (!relaciones.ok || !relaciones.salida) {
  console.error('No hay datos de demostración. Enciende la infraestructura y arranca la API una vez.', relaciones.error);
  process.exit(2);
}
console.log('Relaciones');
for (const fila of relaciones.salida.split('\n')) {
  const [tenant, entidad, estado] = fila.split('\t');
  console.log(`  ${tenant.padEnd(15)}${entidad.padEnd(16)}${estado}`);
}

const autorizar = (tenant, relacion, usuario) => `START TRANSACTION;
  INSERT INTO entity_memberships (tenant_id, tenant_entity_id, user_id, role)
  VALUES (UUID_TO_BIN('${tenant}'), UUID_TO_BIN('${relacion}'), UUID_TO_BIN('${usuario}'), 'VIEWER');
  ROLLBACK;`;

const INTENTOS = [
  ['Ana (A) entra en la relación de B', autorizar(A, ABC_EN_B, ANA)],
  ['Ana (A) dice que es de B', autorizar(B, ABC_EN_B, ANA)],
  ['Bruno (B) entra en la relación de A', autorizar(A, ABC_EN_A, BRUNO)],
];

let cruces = 0;
for (const [nombre, sql] of INTENTOS) {
  const r = mysql(sql);
  const codigo = r.error.match(/ERROR (\d+)/)?.[1];
  const regla = r.error.match(/CONSTRAINT `(\w+)`/)?.[1];
  console.log(`\n${nombre}`);
  // Solo cuenta como rechazo si lo impidió una clave foránea: un error cualquiera no demuestra nada
  if (codigo === '1452') console.log(`  RECHAZADO  ERROR 1452  ${regla}`);
  else { cruces++; console.log(`  NO RECHAZADO  ${r.error || 'se escribió el registro'}`); }
}
console.log(cruces ? `\n${cruces} de ${INTENTOS.length} intentos no fueron rechazados` : `\n${INTENTOS.length} de ${INTENTOS.length} rechazados por la base de datos`);
process.exit(cruces ? 1 : 0);
