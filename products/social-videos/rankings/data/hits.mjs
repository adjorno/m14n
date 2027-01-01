import { dates, fading } from './fading.mjs';
import { entries, tracks } from './load.mjs';
import { artistName, songTitle } from './names.mjs';
import { evenParts, slowClimbs } from './pace.mjs';

// Leaves out songs that never reach the place `best`. The points and the order of all others stay the same.
const onlyBest = (items, best) => {
    const kept = items.filter(({ r }) => Math.min(...r) < best);
    const placeOf = (place, week) => kept.filter(({ r }) => r[week] < place).length;
    return kept.map((item) => ({ ...item, r: item.r.map(placeOf) }));
};

// Fewer weeks at number 1 let in more songs. Everyone who leads for `lead` seconds gets a part of the video.
export const greatestHits = ({ among, loss, minimum, seconds, climb, lead, shortest, longest, best = Infinity, withoutPart }) => {
    const weeksAtTop = Map.groupBy(
        entries.filter(({ rank }) => rank === 1),
        ({ track }) => track,
    );
    const takesPart = (track) => (among ? among.has(track) : weeksAtTop.get(track)?.length >= minimum);
    const ranked = fading({
        idsOf: ({ track }) => [track],
        pointsOf: ({ track, rank }) => (takesPart(track) && rank <= 100 ? 100 / rank : 0),
        loss,
        calm: 2,
        digits: 0,
    }).map(({ id, ...item }) => ({ name: songTitle(id), artist: artistName(tracks.get(id).artist), ...item }));
    // A chart can start weeks before its first song qualifies
    const start = dates.findIndex((_, week) => ranked.some(({ r }) => r[week] === 0));
    const all = ranked.map((item) => ({ ...item, r: item.r.slice(start), v: item.v.slice(start) }));
    const items = best < Infinity ? onlyBest(all, best) : all;
    const shown = dates.slice(start);
    const pace = slowClimbs(items, shown.length, seconds, climb);
    const { at, parts } = evenParts({ items, at: pace, shortest: lead }, shortest, longest, withoutPart);
    return { label: `At least ${minimum} weeks at number 1`, swap: 54, parts, dates: shown, at, items };
};
