import fs from 'node:fs';

const rows = (file) =>
    fs
        .readFileSync(`${process.env.EXPORT ?? 'export'}/${file}.tsv`, 'utf8')
        .split('\n')
        .map((line) => line.trimEnd())
        .filter(Boolean)
        .map((line) => line.split('\t').map((value) => value.replaceAll('\\\\', '\\')));

export const artists = new Map(rows('artists'));
export const tracks = new Map(rows('tracks').map(([id, title, artist]) => [id, { title, artist }]));
const { FROM = '', TO } = process.env;
export const entries = rows('entries')
    .map(([date, rank, track]) => ({ date, rank: Number(rank), track }))
    .filter(({ date }) => date >= FROM && (!TO || date <= TO));

const membersOf = new Map();
for (const [collaboration, member] of rows('members')) {
    membersOf.set(collaboration, (membersOf.get(collaboration) ?? new Set()).add(member));
}
export const members = (artist) => [...(membersOf.get(artist) ?? [artist])];
