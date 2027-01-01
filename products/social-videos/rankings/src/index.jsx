import React from 'react';
import { Composition, registerRoot } from 'remotion';
import artists from './data/artists.json';
import eras from './data/eras.json';
import hits from './data/hits.json';
import songs from './data/songs.json';
import { Landscape } from './Landscape';
import { Portrait } from './Portrait';
import { aroundPortrait, FPS, LANDSCAPE_INTRO, SECONDS, stretch } from './timing';

// The files made by data/ranking.mjs contain their own title
const files = import.meta.webpackContext('./data', { recursive: false, regExp: /\.json$/ });
const RANKINGS = files
    .keys()
    .map((file) => ({ id: `${file.slice(2, -5)}-portrait`, data: files(file) }))
    .filter(({ data }) => data.title)
    .map(({ id, data }) => ({ id, data, portrait: true, title: data.title, subtitle: data.subtitle }));

const VIDEOS = [
    ...RANKINGS,
    {
        id: 'eras-portrait',
        portrait: true,
        data: stretch(eras, SECONDS['eras-portrait']),
        title: 'Greatest artists of every era',
        photoBeside: true,
        subtitle: 'Weeks in the top 10 with own songs, fading over time',
    },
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
        subtitle: 'Weeks in the top 10 of the Hot 100, all songs added up',
        legend: 'Color: decade of the first top 10 hit',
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
        subtitle: 'Total weeks in the Hot 100',
        legend: 'Color: decade the song first charted',
    },
];

registerRoot(() =>
    VIDEOS.map(({ id, portrait, ...props }) => {
        const Video = portrait ? Portrait : Landscape;
        const around = portrait ? aroundPortrait(props.data) : LANDSCAPE_INTRO + 5.5;
        return (
            <Composition
                key={id}
                id={id}
                component={() => <Video {...props} />}
                fps={FPS}
                width={portrait ? 1080 : 1920}
                height={portrait ? 1920 : 1080}
                durationInFrames={Math.round((around + props.data.at.at(-1)) * FPS)}
            />
        );
    }),
);
