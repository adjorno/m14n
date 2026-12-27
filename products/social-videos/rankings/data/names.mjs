import { artists, members, tracks } from './load.mjs';

const idOf = (name) => {
    const ids = [...artists].filter(([, x]) => x === name).map(([id]) => id);
    if (ids.length !== 1) throw new Error(`${name}: found ${ids.length} times`);
    return ids[0];
};

// The backing singers of Elvis Presley would otherwise appear next to him with the same songs
const BACKING_SINGERS = idOf('The Jordanaires');

const DISPLAY = {
    Beyonce: 'Beyoncé',
    'Daryl Hall John Oates': 'Daryl Hall & John Oates',
    'Dua Lipa + The Blessed Madonna F/ Madonna & Missy': 'Dua Lipa',
    'Duane Eddy His Twangy Guitar And The Rebels': 'Duane Eddy',
};

export const artistName = (id) => DISPLAY[artists.get(id)] ?? artists.get(id);
export const songTitle = (id) => tracks.get(id).title.replace(/^December 1963.*/, 'December 1963');

export const artistsOf = (track) => members(tracks.get(track).artist).filter((id) => id !== BACKING_SINGERS);

const GUESTS = /\s+(?:featuring|feat\.?|ft\.?|f\/)\s*/i;
export const isJoint = (track) => artistsOf(track).length > 1 || GUESTS.test(artists.get(tracks.get(track).artist));

const letters = (name) =>
    name
        .toLowerCase()
        .normalize('NFD')
        .replace(/[^a-z0-9]/g, '');
const own = new Map();

// The artists before "Featuring", so nobody gets to the top as a guest
export const mainArtistsOf = (track) => {
    if (!own.has(track)) {
        const all = artistsOf(track);
        const main = letters(artists.get(tracks.get(track).artist).split(GUESTS)[0]);
        const found = all.filter((id) => main.includes(letters(artistName(id))));
        own.set(track, found.length ? found : all);
    }
    return own.get(track);
};
