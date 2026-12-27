import { artists, members, tracks } from './load.mjs';

const idOf = (name) => {
    const ids = [...artists].filter(([, x]) => x === name).map(([id]) => id);
    if (ids.length !== 1) throw new Error(`${name}: found ${ids.length} times`);
    return ids[0];
};

// These collaborations are not linked in the database yet
const LINKS = new Map(
    Object.entries({
        'Beyonce Featuring Jay Z': ['Beyonce', 'JAY-Z'],
        'Drake & 21 Savage': ['Drake', '21 Savage'],
        'Drake Featuring 21 Savage': ['Drake', '21 Savage'],
        'DJ Khaled Featuring Drake': ['DJ Khaled', 'Drake'],
    }).map(([collaboration, names]) => [idOf(collaboration), names.map(idOf)]),
);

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

export const artistsOf = (track) => {
    const { artist } = tracks.get(track);
    return (LINKS.get(artist) ?? members(artist)).filter((id) => id !== BACKING_SINGERS);
};
