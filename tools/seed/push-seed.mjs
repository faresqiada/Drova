#!/usr/bin/env node
/**
 * Writes the Cnmn factory document to Firestore (restaurants/{restaurantId}).
 *
 * Dry run by default: it validates the JSON and prints what would be written, then stops.
 * Nothing is written unless you pass --apply AND a service account is configured.
 *
 * Usage:
 *   node tools/seed/push-seed.mjs                 # validate + print, writes nothing
 *   node tools/seed/push-seed.mjs --apply         # actually write
 *
 * Requirements for --apply:
 *   - npm i firebase-admin (not a project dependency; install locally when needed)
 *   - GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account.json
 *     The account needs Cloud Datastore User on the drova-92fc8 project.
 *
 * The document id is the restaurant owner's uid, matching how RestaurantRepositoryImpl reads
 * restaurants (document id == owner uid, one restaurant per owner account). Pass the uid with
 * --uid when applying; there is no default on purpose.
 */
import { readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const seedPath = resolve(here, 'cnmn-factory.json');

const args = process.argv.slice(2);
const apply = args.includes('--apply');
const uidFlag = args.indexOf('--uid');
const ownerUid = uidFlag >= 0 ? args[uidFlag + 1] : '';

const doc = JSON.parse(readFileSync(seedPath, 'utf8'));

function validate(data) {
  const problems = [];
  if (!data.nameAr || !data.nameEn) problems.push('nameAr/nameEn are required');
  if (!data.phone) problems.push('phone is required');
  if (!Array.isArray(data.menu) || data.menu.length === 0) problems.push('menu is empty');

  const ids = new Set();
  const sections = new Set();
  for (const item of data.menu ?? []) {
    if (!item.id) problems.push(`menu item without id in ${item.category}`);
    else if (ids.has(item.id)) problems.push(`duplicate menu id ${item.id}`);
    ids.add(item.id);
    if (!item.nameEn) problems.push(`menu item ${item.id} has no nameEn`);
    if (!(typeof item.price === 'number') || item.price <= 0) {
      problems.push(`menu item ${item.id} has no positive price`);
    }
    sections.add(item.category);
  }
  return { problems, itemCount: data.menu?.length ?? 0, sectionCount: sections.size };
}

const { problems, itemCount, sectionCount } = validate(doc);
if (problems.length > 0) {
  console.error('Seed data is not valid:');
  for (const problem of problems) console.error(`  - ${problem}`);
  process.exit(1);
}

console.log(`Seed: ${seedPath}`);
console.log(`Restaurant: ${doc.nameAr} / ${doc.nameEn}, phone ${doc.phone}`);
console.log(`Menu: ${itemCount} items in ${sectionCount} sections`);

if (!apply) {
  console.log('Dry run. Nothing was written. Re-run with --apply and --uid <owner uid> to write.');
  process.exit(0);
}

if (!ownerUid) {
  console.error('--apply needs --uid <restaurant owner uid>: the document id is the owner uid.');
  process.exit(1);
}
if (!process.env.GOOGLE_APPLICATION_CREDENTIALS) {
  console.error('--apply needs GOOGLE_APPLICATION_CREDENTIALS pointing at a service account JSON.');
  process.exit(1);
}

const { initializeApp, applicationDefault } = await import('firebase-admin/app');
const { getFirestore } = await import('firebase-admin/firestore');

initializeApp({ credential: applicationDefault(), projectId: 'drova-92fc8' });
const firestore = getFirestore();

await firestore
  .collection('restaurants')
  .doc(ownerUid)
  .set({ ...doc, updatedAt: new Date() }, { merge: true });

console.log(`Wrote restaurants/${ownerUid} (${itemCount} menu items).`);
