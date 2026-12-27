import React from 'react';
import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from 'remotion';
import photos from './data/photos.json';
import { Leader } from './Leader';
import { COLOR, DECADE, fontFamily, numbers, shorten } from './theme';
import { FPS, INTRO, leaderAt, rowsAt, weekAt } from './timing';

const LEFT = 60;
const WIDTH = 760;
const TOP = 340;
const PHOTO = 280;
// The apps show their caption and buttons here
const COVERED = { bottom: 320, right: 180 };
const CHART = 1920 - TOP - COVERED.bottom - PHOTO - 30;

const Row = ({ item, value, place, scale, places }) => {
    const ROW = CHART / places;
    const BAR = ROW * 0.46;
    const opacity = interpolate(place, [places - 0.8, places - 0.05], [1, 0], {
        extrapolateLeft: 'clamp',
        extrapolateRight: 'clamp',
    });
    const width = Math.max(4, value * scale);
    return (
        <div
            style={{
                position: 'absolute',
                top: place * ROW,
                width: 1080,
                height: ROW,
                background: COLOR.background,
                opacity,
                zIndex: Math.round(1000 + value),
            }}
        >
            <div
                style={{
                    position: 'absolute',
                    left: LEFT,
                    fontSize: ROW * 0.36,
                    fontWeight: 600,
                    lineHeight: `${ROW * 0.44}px`,
                    whiteSpace: 'nowrap',
                }}
            >
                {shorten(item.name, item.artist ? 30 : 34)}
                {item.artist && (
                    <span style={{ marginLeft: 16, fontSize: ROW * 0.27, fontWeight: 400, color: COLOR.dim }}>
                        {shorten(item.artist, 26)}
                    </span>
                )}
            </div>
            <div
                style={{
                    position: 'absolute',
                    left: LEFT,
                    top: ROW * 0.44,
                    width,
                    height: BAR,
                    background: DECADE[item.decade],
                    borderRadius: '0 8px 8px 0',
                }}
            />
            <div
                style={{
                    ...numbers,
                    position: 'absolute',
                    left: LEFT + width + 14,
                    top: ROW * 0.44,
                    fontSize: ROW * 0.36,
                    lineHeight: `${BAR}px`,
                }}
            >
                {Math.floor(value + 1e-6).toLocaleString('en-US')}
            </div>
        </div>
    );
};

const Hit = ({ hit }) => (
    <div style={{ borderLeft: `7px solid ${DECADE[hit.decade]}`, paddingLeft: 22 }}>
        <div style={{ fontSize: 44, fontWeight: 800, lineHeight: '52px' }}>{shorten(hit.name, 44)}</div>
        <div style={{ fontSize: 34, lineHeight: '46px' }}>{shorten(hit.artist, 32)}</div>
        <div style={{ fontSize: 30, lineHeight: '42px', color: COLOR.dim }}>{hit.weeks} weeks at number 1</div>
    </div>
);

export const Portrait = ({ data, title, subtitle, places = 10 }) => {
    const second = Math.max(0, useCurrentFrame() / FPS - INTRO);
    const rows = rowsAt(data, second, places);
    const leader = leaderAt(data, second);
    const file = photos.artists[leader.artist ?? leader.name];
    const photo = photos.available.includes(file) && file;
    const scale = WIDTH / Math.max(10, ...rows.map((row) => row.value));
    const year = data.dates[Math.floor(weekAt(data.at, second))].slice(0, 4);
    return (
        <AbsoluteFill style={{ background: COLOR.background, fontFamily, color: COLOR.text }}>
            {photo && (
                <div style={{ position: 'absolute', bottom: 0, width: 1080, height: 700, overflow: 'hidden' }}>
                    <Img
                        src={staticFile(`artists/${photo}.jpg`)}
                        style={{
                            width: '100%',
                            height: '100%',
                            objectFit: 'cover',
                            objectPosition: '50% 20%',
                            filter: 'blur(40px)',
                            opacity: 0.45,
                            transform: 'scale(1.15)',
                        }}
                    />
                    <AbsoluteFill style={{ background: `linear-gradient(${COLOR.background} 25%, transparent)` }} />
                </div>
            )}
            <div style={{ position: 'absolute', left: LEFT, top: 90, width: 620 }}>
                <div
                    style={{
                        fontSize: title.length > 32 ? 58 : 66,
                        fontWeight: 800,
                        lineHeight: 1.1,
                        letterSpacing: -1,
                    }}
                >
                    {title}
                </div>
                <div style={{ fontSize: 32, color: COLOR.dim, marginTop: 12 }}>{subtitle}</div>
            </div>
            <div style={{ position: 'absolute', right: 60, top: 86, textAlign: 'right' }}>
                <div style={{ ...numbers, fontSize: 128, lineHeight: 1, letterSpacing: -5 }}>{year}</div>
                <div style={{ fontSize: 42, fontWeight: 800, color: COLOR.accent, marginTop: 10 }}>M14N</div>
            </div>
            <div
                style={{
                    position: 'absolute',
                    top: TOP,
                    width: 1080,
                    height: CHART,
                    overflow: 'hidden',
                    isolation: 'isolate',
                }}
            >
                {rows.map((row) => (
                    <Row key={row.item.name + row.item.artist} {...row} scale={scale} places={places} />
                ))}
            </div>
            <div
                style={{
                    position: 'absolute',
                    top: TOP + CHART * 0.62,
                    right: COVERED.right,
                    fontSize: 150,
                    lineHeight: 1,
                    fontWeight: 800,
                    letterSpacing: -4,
                    opacity: 0.16,
                }}
            >
                M14N
            </div>
            <div
                style={{
                    position: 'absolute',
                    left: LEFT,
                    bottom: COVERED.bottom,
                    width: 1080 - LEFT - COVERED.right - PHOTO - 40,
                    height: PHOTO,
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'flex-end',
                }}
            >
                {leader.top ? <Leader data={data} second={second} portrait /> : <Hit hit={leader} />}
            </div>
            {photo && (
                <Img
                    src={staticFile(`artists/${photo}.jpg`)}
                    style={{
                        position: 'absolute',
                        right: COVERED.right,
                        bottom: COVERED.bottom,
                        width: PHOTO,
                        height: PHOTO,
                        borderRadius: 24,
                        objectFit: 'cover',
                        objectPosition: '50% 20%',
                    }}
                />
            )}
        </AbsoluteFill>
    );
};
