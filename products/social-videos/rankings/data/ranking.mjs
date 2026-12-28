import fs from 'node:fs';
import { numberOnesOf } from './crossing.mjs';
import { RANKINGS } from './rankings.mjs';

const id = process.argv[2];
if (!RANKINGS[id]) throw new Error(`Usage: node data/ranking.mjs <${Object.keys(RANKINGS).join('|')}>`);
const { source, title, from, to, numberOnesOf: genre, subtitle: ownSubtitle, ...options } = RANKINGS[id];

process.env.EXPORT ??= `export/${source}`;
process.env.FROM = from ?? '';
process.env.TO = to ?? '';
const { greatestHits } = await import('./hits.mjs');

const among = genre && new Set([genre].flat().flatMap((name) => [...numberOnesOf(`export/${name}`, process.env.EXPORT)]));
const data = greatestHits({ ...options, among });
const first = data.dates[0].slice(0, 4);
const period = to ? `${first} to ${to.slice(0, 4)}` : `Since ${first}`;
const rule = options.minimum > 1 ? `${options.minimum}+ weeks at number 1` : 'only number 1 hits';
const subtitle = ownSubtitle ?? `${period}, ${rule}`;
fs.writeFileSync(`src/data/${id}.json`, JSON.stringify({ ...data, label: undefined, title, subtitle }));
console.log(`${data.parts.length} parts, ${Math.round(data.at.at(-1) + 5)} seconds`);
