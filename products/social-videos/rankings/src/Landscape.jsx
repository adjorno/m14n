import React from 'react';
import { AbsoluteFill, interpolate, useCurrentFrame, useVideoConfig } from 'remotion';
import songs from '../songs.json';
import { Intro } from './Intro';
import { Logo } from './Logo';
import { Outro } from './Outro';
import { Photos } from './Photos';
import { COLOR, DECADE, fontFamily, heading, numbers, shorten } from './theme';
import { FPS, partAt, rowsAt, screensOf, weekAt } from './timing';

const EDGE = 70;
const BARS = 510;
const WIDTH = 640;
const ROW = 80;
const BAR = 56;
const PLACES = 10;
const PHOTO = { left: 1350, top: 330, width: 500, height: 540 };

const Label = ({ name, artist }) => (
    <div style={{ position: 'absolute', left: EDGE, width: BARS - EDGE - 22, textAlign: 'right', fontWeight: 600 }}>
        {artist ? (
            <>
                <div style={{ fontSize: 30, lineHeight: '32px' }}>{shorten(name, 28)}</div>
                <div style={{ fontSize: 21, lineHeight: '24px', fontWeight: 400, color: COLOR.dim }}>{shorten(artist, 40)}</div>
            </>
        ) : (
            <div style={{ fontSize: name.length > 20 ? 34 : 39, lineHeight: `${BAR}px` }}>{shorten(name, 25)}</div>
        )}
    </div>
);

const Row = ({ item, value, place, scale }) => {
    const opacity = interpolate(place, [PLACES - 0.8, PLACES - 0.05], [1, 0], {
        extrapolateLeft: 'clamp',
        extrapolateRight: 'clamp',
    });
    const width = Math.max(4, value * scale);
    return (
        <div
            style={{
                position: 'absolute',
                top: place * ROW,
                width: '100%',
                height: ROW,
                background: COLOR.background,
                whiteSpace: 'nowrap',
                opacity,
                zIndex: Math.round(1000 + value),
            }}
        >
            <Label {...item} />
            <div
                style={{
                    position: 'absolute',
                    left: BARS,
                    width,
                    height: BAR,
                    background: DECADE[item.decade],
                    borderRadius: '0 8px 8px 0',
                }}
            />
            <div style={{ ...numbers, position: 'absolute', left: BARS + width + 16, fontSize: 36, lineHeight: `${BAR}px` }}>
                {Math.floor(value + 1e-6).toLocaleString('en-US')}
            </div>
        </div>
    );
};

// Who leads, and the song that is playing
const Playing = ({ part: { leader, song: chosen }, top }) => {
    const song = chosen ?? (leader.artist ? leader.name : songs.find(({ name }) => name === leader.name)?.song);
    return (
        <div style={{ position: 'absolute', left: PHOTO.left, top, whiteSpace: 'nowrap' }}>
            <div style={{ fontSize: 40, fontWeight: 600 }}>{shorten(leader.artist ?? leader.name, 24)}</div>
            <div style={{ fontSize: 30, color: COLOR.dim, marginTop: 4 }}>{song && shorten(song, 34)}</div>
        </div>
    );
};

export const Landscape = ({ data, title }) => {
    const screens = screensOf(data);
    const { durationInFrames } = useVideoConfig();
    const frame = useCurrentFrame();
    const outro = (frame - durationInFrames) / FPS + screens.outro;
    const second = Math.max(0, frame / FPS - screens.intro);
    const rows = rowsAt(data, second, PLACES);
    const part = partAt(data, second);
    const scale = WIDTH / Math.max(10, ...rows.map((row) => row.value));
    const year = data.dates[Math.floor(weekAt(data.at, second))].slice(0, 4);
    return (
        <AbsoluteFill style={{ background: COLOR.background, fontFamily, color: COLOR.text }}>
            <div
                style={{
                    ...heading,
                    position: 'absolute',
                    left: EDGE,
                    top: 62,
                    fontSize: 62,
                    letterSpacing: -2,
                    whiteSpace: 'nowrap',
                }}
            >
                {title}
            </div>
            <div style={{ position: 'absolute', right: EDGE, top: 48, textAlign: 'right' }}>
                <div style={{ ...numbers, fontSize: 176, lineHeight: 1, letterSpacing: -5 }}>{year}</div>
                <Logo height={56} color={COLOR.accent} style={{ margin: '16px 0 0 auto' }} />
            </div>
            <div
                style={{
                    position: 'absolute',
                    top: 215,
                    width: PHOTO.left - 30,
                    height: ROW * PLACES,
                    overflow: 'hidden',
                    isolation: 'isolate',
                }}
            >
                {rows.map((row) => (
                    <Row key={row.item.name + row.item.artist} {...row} scale={scale} />
                ))}
            </div>
            <Photos
                part={part}
                style={{ position: 'absolute', ...PHOTO, borderRadius: 24, objectFit: 'cover', objectPosition: '50% 20%' }}
            />
            <Playing part={part} top={PHOTO.top + PHOTO.height + 18} />
            {frame < screens.title * FPS && <Intro second={frame / FPS} title={title} music={screens.music} width={1500} />}
            {outro >= 0 && <Outro second={outro} />}
        </AbsoluteFill>
    );
};
