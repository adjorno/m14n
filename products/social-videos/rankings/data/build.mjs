import fs from 'node:fs';
import { fading } from './fading.mjs';
import { entries, tracks } from './load.mjs';
import { artistName, artistsOf, isJoint, mainArtistsOf, songTitle } from './names.mjs';
import { evenParts, pace, shortLeads, slowClimbs, steady } from './pace.mjs';

const PLACES = 10;
const SECONDS = 78;

// Fewer weeks at number 1 let in more songs. A ranking of one genre will need a lower number.
const HITS = { minimum: 5, seconds: 180, climb: 2.5, lead: 2, shortest: 5, longest: 6 };

// A week with a joint song counts as `joint` points: 1 is the same as a solo song, 0 leaves joint songs out
// Everyone who leads for `lead` seconds gets a part of the video, and each part lasts `shortest` to `longest` seconds
const ERAS = { minimum: 5, seconds: 120, joint: 1, lead: 3, shortest: 7, longest: 9 };
const dates = [...new Set(entries.map((entry) => entry.date))];
const byDate = Map.groupBy(entries, (entry) => entry.date);

// Adds up the weeks of every artist or song. Whoever is ahead stays ahead on a tie.
const count = (idsOf, included) => {
    const totals = new Map();
    const first = new Map();
    const history = new Map();
    const places = new Map();
    let ranking = [];
    dates.forEach((date, week) => {
        const ids = byDate.get(date).filter(included).flatMap(idsOf);
        for (const id of ids) {
            if (!first.has(id)) first.set(id, date);
            totals.set(id, (totals.get(id) ?? 0) + 1);
            history.set(id, (history.get(id) ?? []).concat(week));
        }
        // Only artists and songs of this week can move up
        ranking = [...new Set([...ranking, ...ids])].sort((a, b) => totals.get(b) - totals.get(a)).slice(0, PLACES + 1);
        ranking.slice(0, PLACES).forEach((id, place) => {
            if (!places.has(id)) places.set(id, Array(dates.length).fill(PLACES));
            places.get(id)[week] = place;
        });
    });
    return [...places].map(([id, r]) => ({
        id,
        r,
        v: weekly(history.get(id)),
        decade: Math.floor(first.get(id).slice(0, 4) / 10) * 10,
    }));
};

const weekly = (weeks) => {
    const values = Array(dates.length).fill(0);
    for (const week of weeks) values[week] += 1;
    let sum = 0;
    return values.map((value) => (sum += value));
};

// The three songs with the most weeks so far, stored whenever they change
const topSongs = (artist, included, idsOf = artistsOf) => {
    const weeks = new Map();
    const changes = [];
    dates.forEach((date, week) => {
        const songs = byDate.get(date).filter((entry) => included(entry) && idsOf(entry.track).includes(artist));
        if (!songs.length) return;
        for (const { track } of songs) weeks.set(track, (weeks.get(track) ?? 0) + 1);
        const top = [...weeks].sort((a, b) => b[1] - a[1]).slice(0, 3);
        changes.push([week, top.map(([track, total]) => [songTitle(track), total])]);
    });
    return changes.filter(([, top], i) => JSON.stringify(top) !== JSON.stringify(changes[i - 1]?.[1]));
};

const save = (file, items, at, extra) =>
    fs.writeFileSync(`src/data/${file}.json`, JSON.stringify({ ...extra, dates, at, items }));

const inTop10 = (entry) => entry.rank <= 10;
const artists = count((entry) => artistsOf(entry.track), inTop10).map(({ id, ...item }) => ({
    name: artistName(id),
    ...item,
    top: item.r.some((place) => place < 5) ? topSongs(id, inTop10) : [],
}));
save('artists', artists, pace(artists, dates.length, SECONDS));

const songs = count(
    (entry) => [entry.track],
    () => true,
).map(({ id, ...item }) => ({
    name: songTitle(id),
    artist: artistName(tracks.get(id).artist),
    ...item,
}));
save('songs', songs, steady(dates.length, SECONDS));

const weeksAtTop = Map.groupBy(
    entries.filter(({ rank }) => rank === 1),
    ({ track }) => track,
);
const hits = fading({
    idsOf: ({ track }) => [track],
    pointsOf: ({ track, rank }) => (weeksAtTop.get(track)?.length >= HITS.minimum && rank <= 100 ? 100 / rank : 0),
    calm: 2,
    digits: 0,
}).map(({ id, ...item }) => ({
    name: songTitle(id),
    artist: artistName(tracks.get(id).artist),
    weeks: weeksAtTop.get(id).length,
    ...item,
}));
const hitPace = slowClimbs(hits, dates.length, HITS.seconds, HITS.climb);
const calmHits = evenParts({ items: hits, at: hitPace, shortest: HITS.lead }, HITS.shortest, HITS.longest);
save('hits', hits, calmHits.at, {
    label: `At least ${HITS.minimum} weeks at number 1`,
    swap: 54,
    parts: calmHits.parts,
});

const ownWeeksAtTop = new Map();
for (const { track, rank } of entries) {
    if (rank > 1) continue;
    for (const id of mainArtistsOf(track)) ownWeeksAtTop.set(id, (ownWeeksAtTop.get(id) ?? 0) + 1);
}
const eras = fading({
    idsOf: ({ track }) => mainArtistsOf(track).filter((id) => ownWeeksAtTop.get(id) >= ERAS.minimum),
    pointsOf: (entry) => (inTop10(entry) ? (isJoint(entry.track) ? ERAS.joint : 1) : 0),
    calm: 1,
    digits: 2,
}).map(({ id, ...item }) => ({
    name: artistName(id),
    ...item,
    top: item.r.some((place) => place < 5) ? topSongs(id, inTop10, mainArtistsOf) : [],
}));
const eraPace = shortLeads(eras, dates.length, ERAS.seconds);
const calm = evenParts({ items: eras, at: eraPace, shortest: ERAS.lead }, ERAS.shortest, ERAS.longest);
save('eras', eras, calm.at, { swap: 45, parts: calm.parts });
