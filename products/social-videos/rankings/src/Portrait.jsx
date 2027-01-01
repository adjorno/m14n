import React from 'react';
import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame, useVideoConfig } from 'remotion';
import photos from './data/photos.json';
import { Intro } from './Intro';
import { Logo } from './Logo';
import { COLOR, DECADE, fontFamily, heading, numbers, shorten, titleSize } from './theme';
import { Outro } from './Outro';
import { FPS, partAt, rowsAt, screensOf, weekAt } from './timing';

// Instagram covers the top, the bottom and the lower right with its own elements, and tall phones cut off the sides
const FREE = { top: 270, left: 100, right: 980, besideButtons: 885 };
const LEFT = FREE.left;
const WIDTH = 680;
const TOP = 500;
// YouTube covers more of the bottom than Instagram
const SHORT = { chart: 735, photo: 270, photoBottom: 1530, name: 34, places: 7 };
// Beside the last bars, the photo only fits if these bars and their names stay short
const BELOW = { chart: 920, photo: 250, photoBottom: 1685, name: 34 };
const BESIDE = { chart: 1070, photo: 215, photoBottom: 1630, name: 25 };

// Guests are left out when the line would not fit
const artistNextTo = ({ name, artist }) => {
    const space = Math.min(26, 46 - Math.min(34, name.length));
    return shorten(artist.length > space ? artist.split(' Featuring ')[0] : artist, space);
};

const Row = ({ item, value, place, scale, places, layout }) => {
    const ROW = layout.chart / places;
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
                {shorten(item.name, item.artist ? 30 : layout.name)}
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

export const Portrait = ({ data, title, photoBeside = false }) => {
    const layout = data.format === 'short' ? SHORT : photoBeside ? BESIDE : BELOW;
    const { places = 10 } = layout;
    const screens = screensOf(data);
    const { durationInFrames } = useVideoConfig();
    const frame = useCurrentFrame();
    const outro = (frame - durationInFrames) / FPS + screens.outro;
    const second = Math.max(0, frame / FPS - screens.intro);
    const rows = rowsAt(data, second, places);
    const part = partAt(data, second);
    const scale = WIDTH / Math.max(10, ...rows.map((row) => row.value));
    const year = data.dates[Math.floor(weekAt(data.at, second))].slice(0, 4);
    return (
        <AbsoluteFill style={{ background: COLOR.background, fontFamily, color: COLOR.text }}>
            <div style={{ position: 'absolute', left: LEFT, top: FREE.top + 4, width: 590 }}>
                <div
                    style={{
                        ...heading,
                        fontSize: titleSize(title, { normal: 66, long: 58 }),
                        lineHeight: 1.08,
                        letterSpacing: -2,
                        textWrap: 'balance',
                    }}
                >
                    {title}
                </div>
            </div>
            <div style={{ position: 'absolute', right: 1080 - FREE.right, top: FREE.top, textAlign: 'right' }}>
                <div style={{ ...numbers, fontSize: 128, lineHeight: 1, letterSpacing: -5 }}>{year}</div>
                <Logo height={52} color={COLOR.accent} style={{ margin: '14px -4px 0 auto' }} />
            </div>
            <div
                style={{
                    position: 'absolute',
                    top: TOP,
                    width: 1080,
                    height: layout.chart,
                    overflow: 'hidden',
                    isolation: 'isolate',
                }}
            >
                {rows.map((row) => (
                    <Row key={row.item.name + row.item.artist} {...row} scale={scale} places={places} layout={layout} />
                ))}
            </div>
            <Photos
                part={part}
                style={{
                    position: 'absolute',
                    right: 1080 - FREE.besideButtons,
                    bottom: 1920 - layout.photoBottom,
                    width: layout.photo,
                    height: layout.photo,
                    borderRadius: 24,
                    objectFit: 'cover',
                    objectPosition: '50% 20%',
                }}
            />
            {frame < screens.title * FPS && <Intro second={frame / FPS} title={title} music={screens.music} />}
            {outro >= 0 && <Outro second={outro} />}
        </AbsoluteFill>
    );
};
