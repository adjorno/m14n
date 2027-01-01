import fs from 'node:fs';

const rows = (folder, file) =>
    fs
        .readFileSync(`${folder}/${file}.tsv`, 'utf8')
        .trim()
        .split(/\r?\n/)
        .map((line) => line.split('\t'));

const simple = (name) =>
    name
        .toLowerCase()
        .replace(/\s(?:featuring|feat\.?|with|x|&|and)\s.*/, '')
        .replace(/\(.*?\)/g, '')
        .replace(/^the /, '')
        .replace(/[^\p{L}\p{N}]/gu, '');

// The charts have different ids, so a song is recognized by its title and its first artist
const songs = (folder) => {
    const artists = new Map(rows(folder, 'artists'));
    return new Map(rows(folder, 'tracks').map(([id, title, artist]) => [id, `${simple(title)}|${simple(artists.get(artist))}`]));
};

/** The ids in `folder` of all songs that were number 1 in `genreFolder`. With `alsoIn`, they also have to be in that chart. */
export const numberOnesOf = (genreFolder, folder, alsoIn) => {
    const genre = songs(genreFolder);
    const tops = new Set(rows(genreFolder, 'entries').filter(([, rank]) => rank === '1').map(([, , id]) => genre.get(id)));
    const allowed = alsoIn ? new Set(songs(alsoIn).values()) : tops;
    return new Set([...songs(folder)].filter(([, song]) => tops.has(song) && allowed.has(song)).map(([id]) => id));
};
