import React from 'react';
import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from 'remotion';
import photos from './data/photos.json';
import { Logo } from './Logo';
import { COLOR, DECADE, fontFamily, heading, numbers, shorten } from './theme';
import { FPS, INTRO, partAt, rowsAt, weekAt } from './timing';

const LEFT = 60;
const WIDTH = 760;
const TOP = 340;
const PHOTO = 280;
// The apps show their buttons on the right. Their caption covers about 320 pixels at the bottom, which is not kept free.
const COVERED = { bottom: 70, right: 180 };
const CHART = 1920 - TOP - COVERED.bottom - PHOTO - 30;

// Guests are left out when the line would not fit
const artistNextTo = ({ name, artist }) => {
    const space = Math.min(26, 46 - Math.min(34, name.length));
    return shorten(artist.length > space ? artist.split(' Featuring ')[0] : artist, space);
};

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
                        {artistNextTo(item)}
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

// Without an own photo, a collaboration shows its first artist
const PARTNERS = /\s*(?:,|\s\(?(?:featuring|&|and|x|with|\+)\s).*/i;

const photoOf = (leader) => {
    const name = leader && (leader.artist ?? leader.name);
    const file = name && (photos.artists[name] ?? photos.artists[name.replace(PARTNERS, '')]);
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
            <div style={{ position: 'absolute', left: LEFT, top: 90, width: 660 }}>
                <div
                    style={{
                        ...heading,
                        fontSize: title.length > 29 ? 53 : 62,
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
                <div
                    style={{
                        ...heading,
                        display: 'flex',
                        justifyContent: 'flex-end',
                        alignItems: 'center',
                        gap: 14,
                        fontSize: 42,
                        color: COLOR.accent,
                        marginTop: 10,
                    }}
                >
                    <Logo height={36} color={COLOR.accent} />
                    M14N
                </div>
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
                    opacity: 0.16,
                }}
            >
                <Logo height={190} color={COLOR.text} />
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
