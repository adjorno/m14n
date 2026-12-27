import React from 'react';
import { COLOR, DECADE, numbers, shorten } from './theme';
import { partAt, weekAt } from './timing';

const HIDE = 0.5;
const SHOW = 1;

// The old text goes away before the new one appears
const textAt = ({ leader, before, since }) =>
    before && since < HIDE
        ? { leader: before, opacity: 1 - since / HIDE }
        : { leader, opacity: before ? Math.min(1, (since - HIDE) / SHOW) : 1 };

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

const Hit = ({ hit }) => (
    <div style={{ borderLeft: `7px solid ${DECADE[hit.decade]}`, paddingLeft: 22 }}>
        <div style={{ fontSize: 44, fontWeight: 800, lineHeight: '52px' }}>{shorten(hit.name, 44)}</div>
        <div style={{ fontSize: 34, lineHeight: '46px' }}>{shorten(hit.artist, 32)}</div>
        <div style={{ fontSize: 30, lineHeight: '42px', color: COLOR.dim }}>{hit.weeks} weeks at number 1</div>
    </div>
);

export const Leader = ({ data, second }) => {
    const { leader, opacity } = textAt(partAt(data, second));
    const week = Math.floor(weekAt(data.at, second));
    if (!leader.top) {
        return (
            <div style={{ opacity }}>
                <Hit hit={leader} />
            </div>
        );
    }
    const songs = leader.top.findLast(([from]) => from <= week)?.[1] ?? [];
    const color = DECADE[leader.decade];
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
