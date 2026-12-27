import React from 'react';
import { COLOR, DECADE, numbers, shorten } from './theme';
import { FPS, leaderAt, weekAt } from './timing';

const fadeIn = (data, second, leader) => {
    for (let i = 1; i <= 9; i++) {
        if (second - i / FPS >= 0 && leaderAt(data, second - i / FPS) !== leader) return i / 10;
    }
    return 1;
};

const Songs = ({ songs, size, line, max }) =>
    songs.map(([title, weeks]) => (
        <div
            key={title}
            style={{
                display: 'flex',
                justifyContent: 'space-between',
                fontSize: size,
                lineHeight: line,
                whiteSpace: 'nowrap',
            }}
        >
            <span>{shorten(title, max)}</span>
            <span style={numbers}>{weeks}</span>
        </div>
    ));

export const Leader = ({ data, second, portrait }) => {
    const leader = leaderAt(data, second);
    const week = Math.floor(weekAt(data.at, second));
    const songs = leader.top.findLast(([from]) => from <= week)?.[1] ?? [];
    const color = DECADE[leader.decade];
    const opacity = fadeIn(data, second, leader);
    if (portrait) {
        return (
            <div style={{ height: 170, opacity, borderLeft: `7px solid ${color}`, paddingLeft: 22 }}>
                <div
                    style={{
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'baseline',
                        lineHeight: '50px',
                        whiteSpace: 'nowrap',
                    }}
                >
                    <span style={{ fontSize: 38, fontWeight: 800 }}>{leader.name}</span>
                    <span style={{ fontSize: 24, color: COLOR.dim }}>Weeks in the top 10</span>
                </div>
                <Songs songs={songs} size={30} line="39px" max={34} />
            </div>
        );
    }
    return (
        <div style={{ display: 'flex', gap: 26, alignItems: 'center', opacity }}>
            <div style={{ textAlign: 'right' }}>
                <div style={{ fontSize: 20, color: COLOR.dim }}>Most weeks in the top 10</div>
                <div style={{ fontSize: 32, fontWeight: 800, whiteSpace: 'nowrap' }}>{leader.name}</div>
            </div>
            <div style={{ width: 6, height: 92, borderRadius: 3, background: color }} />
            <div style={{ width: 340, height: 96 }}>
                <Songs songs={songs} size={23} line="32px" max={24} />
            </div>
        </div>
    );
};
