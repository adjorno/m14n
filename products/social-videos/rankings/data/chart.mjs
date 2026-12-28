// Turns the JSON files of a chart into the tables that load.mjs reads. See README.md.
// With several charts, each one ends where the next one starts.
import fs from 'node:fs';
import path from 'node:path';

const sources = process.argv.slice(2);
const target = sources.pop();
if (!sources.length) throw new Error('Usage: node data/chart.mjs <folder with the JSON files of a chart>... <export folder>');

const letters = (text) => text.toLowerCase().replace(/[^\p{L}\d]/gu, '');
const artists = new Map();
const tracks = new Map();
const entries = [];

// The same name is sometimes written with other capitals or punctuation
const artistId = (name) => {
    const key = letters(name);
    if (!artists.has(key)) artists.set(key, { id: artists.size + 1, name });
    return artists.get(key).id;
};
const trackId = (title, artist) => {
    const key = `${letters(title)}|${artist}`;
    if (!tracks.has(key)) tracks.set(key, { id: tracks.size + 1, title, artist });
    return tracks.get(key).id;
};
const isSaturday = (date) => new Date(date).getUTCDay() === 6;

const charts = sources.map((source) =>
    fs
        .readdirSync(source)
        .sort()
        .map((file) => ({ file, ...JSON.parse(fs.readFileSync(path.join(source, file))) })),
);
const weeks = charts.flatMap((chart, i) => chart.filter((week) => !charts[i + 1] || week.chart_date < charts[i + 1][0].chart_date));

for (const { file, ...chart } of weeks) {
    // Every chart has an extra one dated Wednesday, 3 January 2018
    if (!isSaturday(chart.chart_date)) {
        console.log(`Skipped ${file}: not a Saturday`);
        continue;
    }
    for (const { rank, title, artist } of chart.tracks) {
        entries.push([chart.chart_date, rank, trackId(title.trim(), artistId(artist.trim()))]);
    }
}

const GUESTS = /\s+(?:featuring|feat\.?|ft\.?|f\/|with|x)\s+/i;
const members = [...artists.values()].flatMap(({ id, name }) => {
    const main = name.split(GUESTS)[0].trim();
    return main && main !== name ? [[id, artistId(main)]] : [];
});

const save = (name, rows) =>
    fs.writeFileSync(path.join(target, `${name}.tsv`), rows.map((row) => row.join('\t')).join('\n'));

fs.mkdirSync(target, { recursive: true });
save(
    'artists',
    [...artists.values()].map(({ id, name }) => [id, name]),
);
save(
    'tracks',
    [...tracks.values()].map(({ id, title, artist }) => [id, title, artist]),
);
save('entries', entries);
save('members', members);
console.log(`${entries.length} entries, ${tracks.size} songs, ${artists.size} artists`);
