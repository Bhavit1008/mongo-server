#!/usr/bin/env node
/**
 * One-time backup of every file stored in Cloudinary to a local folder,
 * organised by what it belongs to, ready to drop into Google Drive.
 *
 *   node scripts/backup-photos.mjs --dry-run          # list only, downloads nothing
 *   node scripts/backup-photos.mjs                    # back up to F:\SETU-Photo-Backup
 *   node scripts/backup-photos.mjs --out "D:\Backup"  # back up somewhere else
 *
 * - Lists EVERYTHING in Cloudinary (images, videos, documents) via the Admin
 *   API — including files no longer linked to any slab — so nothing is missed.
 * - Names files after the slab / block / marble / architect they belong to,
 *   using the live database (via the backend API).
 * - Downloads the untouched originals. Each download counts toward Cloudinary
 *   bandwidth (~1 credit per GB); --dry-run costs nothing.
 * - Safe to stop and re-run: files already saved at the right size are skipped.
 * - Writes manifest.csv mapping every saved file to its Cloudinary URL and the
 *   records using it, so photos can be restored or migrated later.
 *
 * Reads the Cloudinary keys from src/main/resources/application.properties and
 * never prints them. Requires Node 18+ (built-in fetch).
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const API = 'https://setu-crm.onrender.com';
const CONCURRENCY = 4;

// ── Args ──────────────────────────────────────────────────────────────────
const args = process.argv.slice(2);
const DRY_RUN = args.includes('--dry-run');
const outIdx = args.indexOf('--out');
const OUT = outIdx !== -1 ? args[outIdx + 1] : 'F:\\SETU-Photo-Backup';

// ── Cloudinary credentials, from the backend config ───────────────────────
const here = path.dirname(fileURLToPath(import.meta.url));
const propsFile = path.join(here, '..', 'src', 'main', 'resources', 'application.properties');
const props = Object.fromEntries(
  fs.readFileSync(propsFile, 'utf8').split(/\r?\n/)
    .filter(l => l.includes('=') && !l.trim().startsWith('#'))
    .map(l => [l.slice(0, l.indexOf('=')).trim(), l.slice(l.indexOf('=') + 1).trim()])
);
const CLOUD = props['cloudinary.cloud-name'];
const AUTH = 'Basic ' + Buffer.from(`${props['cloudinary.api-key']}:${props['cloudinary.api-secret']}`).toString('base64');
if (!CLOUD || !props['cloudinary.api-key']) {
  console.error('Cloudinary settings not found in', propsFile);
  process.exit(1);
}

// ── Helpers ───────────────────────────────────────────────────────────────
const safe = s => (String(s ?? '').trim() || 'unnamed').replace(/[\\/:*?"<>|]+/g, '-').replace(/\s+/g, ' ').slice(0, 80);
const mb = b => (b / 1e6).toFixed(1) + ' MB';

/** Cloudinary public_id from any delivery URL (drops transformations, version and extension). */
function publicIdOf(url) {
  const m = String(url).match(/res\.cloudinary\.com\/[^/]+\/(?:image|video|raw)\/upload\/(.+)$/);
  if (!m) return null;
  const parts = m[1].split('?')[0].split('/');
  const vIdx = parts.findIndex(p => /^v\d+$/.test(p));
  const rest = vIdx >= 0 ? parts.slice(vIdx + 1) : parts.filter(p => !p.includes(',') && !/^[a-z]{1,3}_/.test(p));
  return rest.join('/').replace(/\.[a-z0-9]+$/i, '');
}

async function getJson(url, headers = {}) {
  for (let attempt = 1; ; attempt++) {
    try {
      const res = await fetch(url, { headers });
      if (!res.ok) throw new Error(`HTTP ${res.status} for ${url.split('?')[0]}`);
      return await res.json();
    } catch (e) {
      if (attempt >= 3) throw e;
      await new Promise(r => setTimeout(r, 3000 * attempt)); // Render may be cold-starting
    }
  }
}

// ── 1. Everything stored in Cloudinary ────────────────────────────────────
async function listCloudinary() {
  const all = [];
  for (const type of ['image', 'video', 'raw']) {
    let cursor = '';
    do {
      const url = `https://api.cloudinary.com/v1_1/${CLOUD}/resources/${type}/upload?max_results=500${cursor ? '&next_cursor=' + cursor : ''}`;
      const page = await getJson(url, { Authorization: AUTH });
      all.push(...(page.resources || []));
      cursor = page.next_cursor || '';
    } while (cursor);
  }
  return all;
}

// ── 2. Who uses each file (from the live database) ────────────────────────
async function buildUsage() {
  /** public_id -> [{ folder, label }] */
  const usage = new Map();
  const add = (url, folder, label) => {
    const id = url && publicIdOf(url);
    if (!id) return;
    if (!usage.has(id)) usage.set(id, []);
    usage.get(id).push({ folder, label });
  };

  const products = (await getJson(`${API}/products?page=0&size=5000`)).content || [];
  for (const p of products) {
    const kind = (p.category || '').toLowerCase() === 'block' ? 'Blocks' : 'Slabs';
    const code = p.slabNumber || p.productCode || p.id;
    const folder = path.join(kind, safe(code));
    add(p.favoriteImageUrl, folder, `${code} favourite`);
    (p.imageUrls || []).forEach((u, i) => add(u, folder, `${code} photo ${i + 1}`));
    if (p.imageUrl) add(p.imageUrl, folder, `${code} photo`);
    (p.pieces || []).forEach(pc => add(pc.imageUrl, folder, `${code} piece ${pc.id}`));
    const sb = p.sourceBlock;
    if (sb) {
      (sb.imageUrls || []).forEach((u, i) => add(u, folder, `${code} source block ${i + 1}`));
      add(sb.imageUrl, folder, `${code} source block`);
    }
  }

  const marbles = await getJson(`${API}/catalogue/all`);
  const media = ['mainSlabPhotoUrl', 'bookmatchPhotoUrl', 'blockPhotoUrl', 'mineQuarryPhotoUrl', 'view360Url', 'quarryVideoUrl'];
  for (const m of marbles) {
    const name = m.alternateTradeName || m.itemCode || m.id;
    for (const f of media) add(m[f], path.join('Marble Master', safe(name)), `${name} ${f.replace(/Url$/, '')}`);
  }

  try {
    const architects = await getJson(`${API}/architects/all`);
    const nameById = new Map();
    for (const a of architects) {
      const name = a.companyName || a.name || a.id;
      nameById.set(a.id, name);
      add(a.photoUrl, path.join('Architects', safe(name)), `${name} photo`);
      add(a.logoUrl, path.join('Architects', safe(name)), `${name} logo`);
    }
    const docs = await getJson(`${API}/architects/documents/all`);
    for (const d of docs) {
      const name = nameById.get(d.architectId) || 'Unknown architect';
      add(d.fileUrl, path.join('Architects', safe(name), 'documents'), `${name} ${d.fileName || d.title || 'document'}`);
    }
  } catch (e) {
    console.warn('  (architects skipped:', e.message + ')');
  }

  return { usage, productCount: products.length };
}

// ── 3. Download ───────────────────────────────────────────────────────────
async function download(url, dest, bytes) {
  if (fs.existsSync(dest) && fs.statSync(dest).size === bytes) return 'skipped';
  fs.mkdirSync(path.dirname(dest), { recursive: true });
  for (let attempt = 1; ; attempt++) {
    try {
      const res = await fetch(url);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const buf = Buffer.from(await res.arrayBuffer());
      fs.writeFileSync(dest + '.part', buf);
      fs.renameSync(dest + '.part', dest);
      return 'saved';
    } catch (e) {
      if (attempt >= 3) throw e;
      await new Promise(r => setTimeout(r, 2000 * attempt));
    }
  }
}

// ── Main ──────────────────────────────────────────────────────────────────
console.log(DRY_RUN ? 'DRY RUN — nothing will be downloaded.\n' : `Backing up to ${OUT}\n`);
console.log('Listing files in Cloudinary…');
const resources = await listCloudinary();
console.log('Reading slabs, blocks, marbles and architects from the database…');
const { usage, productCount } = await buildUsage();

// Plan a destination for every file; numbered within each folder.
const counters = new Map();
const plan = resources.map(r => {
  const refs = usage.get(r.public_id) || [];
  const folder = refs.length ? refs[0].folder : 'Unlinked (not used by any record)';
  const n = (counters.get(folder) || 0) + 1;
  counters.set(folder, n);
  const ext = r.format ? '.' + r.format : path.extname(r.secure_url) || '';
  const base = refs.length ? safe(path.basename(folder)) + '_' + String(n).padStart(2, '0') : safe(r.public_id.split('/').pop());
  return { r, refs, dest: path.join(OUT, folder, base + ext) };
});

const linked = plan.filter(p => p.refs.length);
const total = plan.reduce((s, p) => s + (p.r.bytes || 0), 0);
console.log(`\n${productCount} products in the database`);
console.log(`${resources.length} files in Cloudinary (${mb(total)})`);
console.log(`  ${linked.length} used by a slab/block/marble/architect`);
console.log(`  ${plan.length - linked.length} not used by any record — saved under "Unlinked"`);
console.log(`Estimated Cloudinary usage for a full backup: ~${(total / 1.0737e9).toFixed(1)} credits\n`);

if (DRY_RUN) {
  for (const p of plan.slice(0, 8)) console.log('  e.g.', path.relative(OUT, p.dest));
  process.exit(0);
}

let done = 0, saved = 0, skipped = 0;
const failed = [];
let next = 0;
async function worker() {
  while (next < plan.length) {
    const p = plan[next++];
    try {
      (await download(p.r.secure_url, p.dest, p.r.bytes)) === 'saved' ? saved++ : skipped++;
    } catch (e) {
      failed.push({ p, error: e.message });
    }
    done++;
    if (done % 25 === 0 || done === plan.length) process.stdout.write(`\r  ${done}/${plan.length} files`);
  }
}
await Promise.all(Array.from({ length: CONCURRENCY }, worker));

// Manifest — open in Excel to find any photo, or to restore/migrate later.
const csv = v => `"${String(v ?? '').replace(/"/g, '""')}"`;
const rows = [['saved_as', 'used_by', 'cloudinary_url', 'public_id', 'type', 'bytes', 'uploaded']].map(r => r.map(csv).join(','));
for (const p of plan) {
  rows.push([path.relative(OUT, p.dest), p.refs.map(x => x.label).join('; '), p.r.secure_url, p.r.public_id,
    p.r.resource_type, p.r.bytes, p.r.created_at].map(csv).join(','));
}
fs.mkdirSync(OUT, { recursive: true });
fs.writeFileSync(path.join(OUT, 'manifest.csv'), '\uFEFF' + rows.join('\r\n'));

console.log(`\n\nDone: ${saved} downloaded, ${skipped} already there, ${failed.length} failed.`);
if (failed.length) {
  console.log('Failed (re-run the script to retry just these):');
  failed.slice(0, 20).forEach(f => console.log('  ', path.relative(OUT, f.p.dest), '—', f.error));
}
console.log(`Manifest: ${path.join(OUT, 'manifest.csv')}`);
