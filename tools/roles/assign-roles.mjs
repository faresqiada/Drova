#!/usr/bin/env node
/**
 * DROVA role assignment.
 *
 * Sets a user's role in the two places the app actually reads:
 *   1. Firebase Auth custom claims -> { role: 'CUSTOMER'|'CAPTAIN'|'RESTAURANT', admin: boolean }
 *      (firestore.rules gates every read/write on request.auth.token.role)
 *   2. Firestore /users/{uid}.role (the app resolves authorization from this document)
 *
 * Dry run by default. Nothing is written without --apply.
 *
 * Usage:
 *   node tools/roles/assign-roles.mjs --project drova-xxxx --file tools/roles/roles.json
 *   node tools/roles/assign-roles.mjs --project drova-xxxx --file tools/roles/roles.json --apply
 *
 * Credentials: GOOGLE_APPLICATION_CREDENTIALS must point at a service account JSON
 * with the Firebase Auth Admin + Cloud Datastore User roles.
 */
import { readFileSync } from 'node:fs';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore } from 'firebase-admin/firestore';

const ROLES = new Set(['CUSTOMER', 'CAPTAIN', 'RESTAURANT']);

function parseArgs(argv) {
  const args = { apply: false, file: null, project: null };
  for (let i = 2; i < argv.length; i += 1) {
    const a = argv[i];
    if (a === '--apply') args.apply = true;
    else if (a === '--file') args.file = argv[++i];
    else if (a === '--project') args.project = argv[++i];
    else throw new Error(`Unknown argument: ${a}`);
  }
  if (!args.file) throw new Error('--file is required');
  return args;
}

function loadPlan(path) {
  const plan = JSON.parse(readFileSync(path, 'utf8'));
  if (!plan || !Array.isArray(plan.users)) throw new Error('plan must have a "users" array');
  const protectedAccounts = Array.isArray(plan.protected) ? plan.protected : [];
  return { users: plan.users, protectedAccounts };
}

function normalisePhone(phone) {
  return String(phone).replace(/[^\d]/g, '').replace(/^0+/, '');
}

/** The owner's account is never touched, whatever the plan says. */
function isProtected(account, protectedAccounts) {
  return protectedAccounts.some((p) =>
    (p.uid && account.uid && p.uid === account.uid) ||
    (p.phone && account.phone && normalisePhone(p.phone) === normalisePhone(account.phone)) ||
    (p.email && account.email && p.email.toLowerCase() === account.email.toLowerCase()));
}

async function resolveUser(auth, entry) {
  if (entry.uid) return auth.getUser(entry.uid);
  if (entry.phone) return auth.getUserByPhoneNumber(entry.phone);
  if (entry.email) return auth.getUserByEmail(entry.email);
  throw new Error(`entry needs uid, phone or email: ${JSON.stringify(entry)}`);
}

async function main() {
  const args = parseArgs(process.argv);
  const { users, protectedAccounts } = loadPlan(args.file);

  initializeApp({ credential: applicationDefault(), projectId: args.project ?? undefined });
  const auth = getAuth();
  const db = getFirestore();

  const rows = [];
  for (const entry of users) {
    if (!ROLES.has(entry.role)) throw new Error(`bad role "${entry.role}" for ${JSON.stringify(entry)}`);
    const record = await resolveUser(auth, entry);
    const userDoc = await db.collection('users').doc(record.uid).get();
    rows.push({
      entry,
      record,
      docRole: userDoc.exists ? userDoc.get('role') : undefined,
      claimRole: record.customClaims?.role,
    });
  }

  const blocked = rows.filter((r) => isProtected(
    { uid: r.record.uid, phone: r.record.phoneNumber, email: r.record.email },
    protectedAccounts,
  ));
  if (blocked.length) {
    for (const hit of blocked) {
      console.error(`REFUSED: ${hit.record.uid} is on the protected list; the owner's role is never changed.`);
    }
    throw new Error('plan touches a protected account; nothing was written');
  }

  console.log(`mode: ${args.apply ? 'APPLY' : 'DRY RUN'}`);
  console.log('uid'.padEnd(30), 'account'.padEnd(24), 'doc role'.padEnd(12), 'claim role'.padEnd(12), '-> new role');
  for (const r of rows) {
    console.log(
      r.record.uid.padEnd(30),
      String(r.record.phoneNumber ?? r.record.email ?? '').padEnd(24),
      String(r.docRole ?? '-').padEnd(12),
      String(r.claimRole ?? '-').padEnd(12),
      `-> ${r.entry.role}${r.entry.admin ? ' +admin' : ''}`,
    );
  }

  if (!args.apply) {
    console.log('\nDry run: nothing written. Re-run with --apply to commit.');
    return;
  }

  for (const r of rows) {
    const claims = { ...(r.record.customClaims ?? {}), role: r.entry.role };
    if (typeof r.entry.admin === 'boolean') claims.admin = r.entry.admin;
    await auth.setCustomUserClaims(r.record.uid, claims);
    await db.collection('users').doc(r.record.uid).set(
      { role: r.entry.role, updatedAt: new Date().toISOString() },
      { merge: true },
    );
    console.log(`updated ${r.record.uid} -> ${r.entry.role}`);
  }
  console.log('\nDone. Users must sign in again (or the app must refresh its token) for the new claims to apply.');
}

main().catch((err) => {
  console.error(`ERROR: ${err.message}`);
  process.exit(1);
});
