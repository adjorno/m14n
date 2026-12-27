import React from 'react';
import { Composition, registerRoot } from 'remotion';
import alternative from './data/alternative.json';
import artists from './data/artists.json';
import eras from './data/eras.json';
import hits from './data/hits.json';
import songs from './data/songs.json';
import { Landscape } from './Landscape';
import { Portrait } from './Portrait';
import { FPS, INTRO, SECONDS, stretch } from './timing';

const VIDEOS = [
    {
        id: 'alternative-portrait',
        portrait: true,
        data: stretch(alternative, SECONDS['alternative-portrait']),
        title: 'The greatest alternative hits',
        subtitle: `Since 1988, ${alternative.label.toLowerCase()}`,
    },
    {
        id: 'eras-portrait',
        portrait: true,
        data: stretch(eras, SECONDS['eras-portrait']),
        title: 'The biggest artist of every era',
        subtitle: 'Weeks in the top 10 with own songs, fading over time',
    },
    {
        id: 'hits-portrait',
        portrait: true,
        data: stretch(hits, SECONDS['hits-portrait']),
        title: 'The greatest number 1 hits since 1958',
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
        title: 'The biggest artists since 1958',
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
        const hold = portrait ? 3.33 : 5.5;
        return (
            <Composition
                key={id}
                id={id}
                component={() => <Video {...props} />}
                fps={FPS}
                width={portrait ? 1080 : 1920}
                height={portrait ? 1920 : 1080}
                durationInFrames={Math.round((INTRO + props.data.at.at(-1) + hold) * FPS)}
            />
        );
    }),
);
