import React from 'react';
import { AbsoluteFill, interpolate, useCurrentFrame } from 'remotion';
import { Leader } from './Leader';
import { COLOR, DECADE, fontFamily, numbers, shorten } from './theme';
import { FPS, INTRO, rowsAt, weekAt } from './timing';

const LEFT = 60;
const WIDTH = 760;
const TOP = 440;
const ROW = 100;
const BAR = 46;

const Row = ({ item, value, place, scale }) => {
    const opacity = interpolate(place, [9.2, 9.95], [1, 0], { extrapolateLeft: 'clamp', extrapolateRight: 'clamp' });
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
                    fontSize: 36,
                    fontWeight: 600,
                    lineHeight: '44px',
                    whiteSpace: 'nowrap',
                }}
            >
                {shorten(item.name, item.artist ? 30 : 34)}
                {item.artist && (
                    <span style={{ marginLeft: 16, fontSize: 27, fontWeight: 400, color: COLOR.dim }}>
                        {shorten(item.artist, 26)}
                    </span>
                )}
            </div>
            <div
                style={{
                    position: 'absolute',
                    left: LEFT,
                    top: 44,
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
                    top: 44,
                    fontSize: 36,
                    lineHeight: `${BAR}px`,
                }}
            >
                {Math.floor(value + 1e-6).toLocaleString('en-US')}
            </div>
        </div>
    );
};

// The apps cover the lower 270 px and the right edge with their buttons
export const Portrait = ({ data, title, subtitle }) => {
    const second = Math.max(0, useCurrentFrame() / FPS - INTRO);
    const rows = rowsAt(data, second);
    const scale = WIDTH / Math.max(10, ...rows.map((row) => row.value));
    const year = data.dates[Math.floor(weekAt(data.at, second))].slice(0, 4);
    return (
        <AbsoluteFill style={{ background: COLOR.background, fontFamily, color: COLOR.text }}>
            <div style={{ position: 'absolute', left: LEFT, top: 150, width: 620 }}>
                <div style={{ fontSize: 66, fontWeight: 800, lineHeight: '72px', letterSpacing: -1 }}>{title}</div>
                <div style={{ fontSize: 32, color: COLOR.dim, marginTop: 12 }}>{subtitle}</div>
            </div>
            <div style={{ position: 'absolute', right: 60, top: 146, textAlign: 'right' }}>
                <div style={{ ...numbers, fontSize: 128, lineHeight: 1, letterSpacing: -5 }}>{year}</div>
                <div style={{ fontSize: 42, fontWeight: 800, color: COLOR.accent, marginTop: 10 }}>M14N</div>
            </div>
            <div style={{ position: 'absolute', top: TOP, width: 1080, height: ROW * 10, overflow: 'hidden' }}>
                {rows.map((row) => (
                    <Row key={row.item.name + row.item.artist} {...row} scale={scale} />
                ))}
            </div>
            <div style={{ position: 'absolute', left: LEFT, top: TOP + ROW * 10 + 30, width: WIDTH }}>
                {data.items[0].top && <Leader data={data} second={second} portrait />}
            </div>
        </AbsoluteFill>
    );
};
