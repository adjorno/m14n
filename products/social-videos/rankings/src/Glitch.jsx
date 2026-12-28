import React from 'react';

const STEP = 0.07;
// Each picture moves some rows: from, to (both in percent of the height), pixels
const PICTURES = [
    [[10, 24, 70], [55, 68, -90]],
    [[0, 12, -60], [35, 52, 80], [80, 92, 50]],
    [[22, 34, 110], [60, 76, -60]],
    [[8, 20, -40], [48, 60, 120], [84, 100, -50]],
    [[40, 56, -80], [70, 88, 60]],
];
const GHOSTS = [
    { color: '#FF4B33', move: 14 },
    { color: '#23C7D9', move: -14 },
];

const Rows = ({ picture, scale, move = 0, children }) => {
    const edges = [...new Set([-5, ...picture.flatMap(([from, to]) => [from, to]), 105])].sort((a, b) => a - b);
    return edges.slice(1).map((to, i) => {
        const from = edges[i];
        const shift = picture.find((row) => row[0] <= from && row[1] >= to)?.[2] ?? 0;
        return (
            <div
                key={from}
                style={{
                    position: 'absolute',
                    inset: 0,
                    transform: `translateX(${(shift + (shift && move)) * scale}px)`,
                    clipPath: `inset(${from}% -5% ${100 - to}% -5%)`,
                }}
            >
                {children}
            </div>
        );
    });
};

// `draw` gets a color and whether the glitch is running
export const Glitch = ({ second, starts, color, scale = 1, draw }) => {
    const start = starts.findLast((x) => second >= x);
    const picture = PICTURES[Math.floor((second - start) / STEP)];
    return (
        <div style={{ position: 'relative' }}>
            <div style={{ opacity: picture ? 0 : 1 }}>{draw(color, false)}</div>
            {picture &&
                [...GHOSTS, { color }].map((layer) => (
                    <Rows key={layer.color} picture={picture} scale={scale} move={layer.move}>
                        {draw(layer.color, true)}
                    </Rows>
                ))}
        </div>
    );
};
