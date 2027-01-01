import React from 'react';
import { Composition, registerRoot } from 'remotion';
import artists from './data/artists.json';
import eras from './data/eras.json';
import hits from './data/hits.json';
import songs from './data/songs.json';
import landscape from '../landscape.json';
import previews from '../preview.json';
import { Landscape } from './Landscape';
import { Portrait } from './Portrait';
import { Preview } from './Preview';
import { FPS, inLandscape, secondsAround, SECONDS, stretch } from './timing';

// The files made by data/ranking.mjs contain their own title
const files = import.meta.webpackContext('./data', { recursive: false, regExp: /\.json$/ });
const RANKINGS = files
    .keys()
    .map((file) => ({ id: file.slice(2, -5), data: files(file) }))
    .filter(({ data }) => data.title)
    .flatMap(({ id, data }) => {
        const video = { id, data, title: data.title, subtitle: data.subtitle };
        return [video, { ...video, id: `${id}-portrait`, portrait: true }];
    });

const ERAS_PORTRAIT = {
    id: 'eras-portrait',
    portrait: true,
    data: stretch(eras, SECONDS['eras-portrait']),
    title: 'Greatest artists of every era',
    photoBeside: true,
    subtitle: 'Weeks in the top 10 with own songs, fading over time',
};

const VIDEOS = [
    ...RANKINGS,
    ERAS_PORTRAIT,
    { ...ERAS_PORTRAIT, id: 'eras-tiktok', forTikTok: true },
    { id: 'eras', data: eras, title: 'Greatest artists of every era' },
    {
        id: 'hits-portrait',
        portrait: true,
        data: stretch(hits, SECONDS['hits-portrait']),
        title: 'Greatest number 1s',
        subtitle: hits.label,
    },
    {
        id: 'artists',
        data: stretch(artists, SECONDS.artists),
        title: 'The biggest artists since 1958',
    },
    {
        id: 'artists-portrait',
        portrait: true,
        data: stretch(artists, SECONDS['artists-portrait']),
        title: 'Biggest artists',
        subtitle: 'Weeks in the top 10 of the Hot 100',
    },
    {
        id: 'songs',
        data: stretch(songs, SECONDS.songs),
        title: 'The longest-running hits since 1958',
    },
];

registerRoot(() => [
    ...VIDEOS.filter(({ id }) => previews[id]).map(({ id, title }) => (
        <Composition
            key={id}
            id={`${id}-preview`}
            component={() => <Preview title={title} faces={previews[id]} />}
            fps={1}
            width={1280}
            height={720}
            durationInFrames={1}
        />
    )),
    ...VIDEOS.map(({ id, portrait, data, ...texts }) => {
        const Video = portrait ? Portrait : Landscape;
        const props = { ...texts, data: portrait ? data : inLandscape(data, landscape[id]) };
        return (
            <Composition
                key={id}
                id={id}
                component={() => <Video {...props} />}
                fps={FPS}
                width={portrait ? 1080 : 1920}
                height={portrait ? 1920 : 1080}
                durationInFrames={Math.round((secondsAround(props.data) + props.data.at.at(-1)) * FPS)}
            />
        );
    }),
]);
