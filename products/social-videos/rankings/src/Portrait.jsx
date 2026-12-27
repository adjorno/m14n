import React from 'react';
import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from 'remotion';
import photos from './data/photos.json';
import { Leader } from './Leader';
import { COLOR, DECADE, fontFamily, numbers, shorten } from './theme';
import { FPS, INTRO, partAt, rowsAt, weekAt } from './timing';

const LEFT = 60;
const WIDTH = 760;
const TOP = 340;
const PHOTO = 280;
// The apps show their buttons on the right. Their caption covers about 320 pixels at the bottom, which is not kept free.
const COVERED = { bottom: 70, right: 180 };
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

const photoOf = (leader) => {
    const file = leader && photos.artists[leader.artist ?? leader.name];
    return photos.available.includes(file) && file;
};

const FADE = 1.5;

// The new photo appears slowly on top of the old one
const Photos = ({ part: { leader, before, since }, style }) => {
    const progress = before ? Math.min(1, since / FADE) : 1;
    const [photo, old] = [photoOf(leader), progress < 1 && photoOf(before)];
    return (
        <>
            {old && <Img src={staticFile(`artists/${old}.jpg`)} style={{ ...style, opacity: photo ? 1 : 1 - progress }} />}
            {photo && <Img src={staticFile(`artists/${photo}.jpg`)} style={{ ...style, opacity: progress }} />}
        </>
    );
};

export const Portrait = ({ data, title, subtitle, places = 10 }) => {
    const second = Math.max(0, useCurrentFrame() / FPS - INTRO);
    const rows = rowsAt(data, second, places);
    const part = partAt(data, second);
    const scale = WIDTH / Math.max(10, ...rows.map((row) => row.value));
    const year = data.dates[Math.floor(weekAt(data.at, second))].slice(0, 4);
    return (
        <AbsoluteFill style={{ background: COLOR.background, fontFamily, color: COLOR.text }}>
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
                {!data.items[0].top && <Leader data={data} second={second} />}
            </div>
            <Photos
                part={part}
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
        </AbsoluteFill>
    );
};
