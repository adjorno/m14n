import React from 'react';
import { AbsoluteFill, interpolate, useCurrentFrame } from 'remotion';
import { Leader } from './Leader';
import { COLOR, DECADE, fontFamily, numbers, shorten } from './theme';
import { FPS, LANDSCAPE_INTRO, rowsAt, weekAt } from './timing';

const LEFT = 560;
const WIDTH = 1140;
const TOP = 200;
const ROW = 75;
const BAR = 56;

const Label = ({ item }) => {
    const style = {
        position: 'absolute',
        right: 1920 - LEFT + 20,
        paddingLeft: 14,
        textAlign: 'right',
        whiteSpace: 'nowrap',
        background: COLOR.background,
        fontWeight: 600,
    };
    if (!item.artist) {
        return (
            <div style={{ ...style, fontSize: item.name.length > 24 ? 31 : 38, lineHeight: `${BAR}px` }}>
                {shorten(item.name, 30)}
            </div>
        );
    }
    return (
        <div style={style}>
            <div style={{ fontSize: 30, lineHeight: '33px' }}>{shorten(item.name, 30)}</div>
            <div style={{ fontSize: 20, fontWeight: 400, color: COLOR.dim, lineHeight: '24px' }}>
                {shorten(item.artist, 42)}
            </div>
        </div>
    );
};

const Row = ({ item, value, place, scale }) => {
    const opacity = interpolate(place, [9.2, 9.95], [1, 0], { extrapolateLeft: 'clamp', extrapolateRight: 'clamp' });
    const width = Math.max(4, value * scale);
    return (
        <div
            style={{
                position: 'absolute',
                top: 8 + place * ROW,
                width: 1920,
                height: BAR,
                opacity,
                zIndex: Math.round(1000 + value),
            }}
        >
            <Label item={item} />
            <div
                style={{
                    position: 'absolute',
                    left: LEFT,
                    width,
                    height: BAR,
                    background: DECADE[item.decade],
                    borderRadius: '0 8px 8px 0',
                    boxShadow: `0 0 0 3px ${COLOR.background}`,
                }}
            />
            <div
                style={{
                    ...numbers,
                    position: 'absolute',
                    left: LEFT + width + 16,
                    padding: '0 6px',
                    fontSize: 32,
                    lineHeight: `${BAR}px`,
                    background: COLOR.background,
                }}
            >
                {Math.floor(value + 1e-6)}
            </div>
        </div>
    );
};

const Grid = ({ max, scale }) => {
    const step = [1, 2, 5, 10, 20, 50, 100].find((x) => x * scale > 150) ?? 200;
    const lines = Array.from({ length: Math.floor(max / step) }, (_, i) => (i + 1) * step);
    return lines.map((x) => (
        <div
            key={x}
            style={{
                position: 'absolute',
                left: LEFT + x * scale,
                top: TOP,
                height: ROW * 10,
                width: 2,
                background: COLOR.grid,
            }}
        />
    ));
};

const Legend = ({ text }) => (
    <div style={{ position: 'absolute', left: 70, bottom: 34 }}>
        <div style={{ fontSize: 20, color: COLOR.dim, marginBottom: 8 }}>{text}</div>
        <div style={{ display: 'flex', gap: 20 }}>
            {Object.entries(DECADE).map(([decade, color]) => (
                <div key={decade} style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 21 }}>
                    <span style={{ width: 18, height: 18, borderRadius: 4, background: color }} />
                    {decade}s
                </div>
            ))}
        </div>
    </div>
);

export const Landscape = ({ data, title, subtitle, legend }) => {
    const frame = useCurrentFrame();
    const second = Math.max(0, frame / FPS - LANDSCAPE_INTRO);
    const rows = rowsAt(data, second);
    const max = Math.max(10, ...rows.map((row) => row.value));
    const date = data.dates[Math.floor(weekAt(data.at, second))];
    const month = new Date(`${date}T00:00Z`).toLocaleString('en', { month: 'long', timeZone: 'UTC' });
    return (
        <AbsoluteFill
            style={{
                background: COLOR.background,
                fontFamily,
                color: COLOR.text,
                opacity: interpolate(frame, [0, 25], [0, 1], { extrapolateRight: 'clamp' }),
            }}
        >
            <div style={{ position: 'absolute', left: 70, top: 44 }}>
                <div style={{ fontSize: 58, fontWeight: 800, letterSpacing: -1 }}>{title}</div>
                <div style={{ fontSize: 29, color: COLOR.dim, marginTop: 4 }}>{subtitle}</div>
            </div>
            <div style={{ position: 'absolute', right: 70, top: 22, textAlign: 'right' }}>
                <div style={{ ...numbers, fontSize: 124, lineHeight: 1, letterSpacing: -3 }}>{date.slice(0, 4)}</div>
                <div style={{ fontSize: 28, color: COLOR.dim }}>{month}</div>
            </div>
            <Grid max={max} scale={WIDTH / max} />
            <div style={{ position: 'absolute', top: TOP, width: 1920, height: ROW * 10 + 4, overflow: 'hidden' }}>
                {rows.map((row) => (
                    <Row key={row.item.name + row.item.artist} {...row} scale={WIDTH / max} />
                ))}
            </div>
            <Legend text={legend} />
            {data.items[0].top && (
                <div style={{ position: 'absolute', right: 270, bottom: 30 }}>
                    <Leader data={data} second={second} />
                </div>
            )}
            <div
                style={{
                    position: 'absolute',
                    right: 70,
                    bottom: 34,
                    fontSize: 44,
                    fontWeight: 800,
                    color: COLOR.accent,
                    letterSpacing: 1,
                }}
            >
                M14N
            </div>
        </AbsoluteFill>
    );
};
