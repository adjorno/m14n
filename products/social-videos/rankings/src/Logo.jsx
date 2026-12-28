import React from 'react';

const GAP = 13;
const LETTERS = [
    { width: 76, slip: 7, legs: [[0, 19], [57, 76]], top: 'M0 60V16H21L38 41 55 16H76V60H57V39L44 58H32L19 39V60Z' },
    { width: 37, slip: 4.5, legs: [[18, 37]], top: 'M0 34 18 16H37V60H18V40L0 52Z' },
    { width: 66, slip: 0, legs: [[39, 58]], top: 'M0 38 29 16H58V39H66V53H58V60H39V53H0ZM39 25 21 39H39Z' },
    { width: 64, slip: 0, legs: [[0, 19], [45, 64]], top: 'M0 60V16H20L45 40V16H64V60H45L19 36V60Z' },
];
const WIDTH = LETTERS.reduce((sum, { width }) => sum + width + GAP, -GAP);

// Overlaps the letter by 0.1, otherwise a thin line is visible
const leg = ([left, right], slip) =>
    `M${left + slip} 59.9H${right + slip}V68H${right}V84H${left}V76H${left - slip}V68H${left + slip}Z` +
    `M${left - slip} 68H${right - slip}V76H${left - slip}Z`;

export const Logo = ({ height, color, slipped = true, style }) => {
    let x = 0;
    return (
        <svg viewBox={`-7 16 ${WIDTH + 14} 68`} height={height} style={{ display: 'block', overflow: 'visible', ...style }}>
            {LETTERS.map(({ width, slip, legs, top }) => {
                const left = x;
                x += width + GAP;
                return (
                    <g key={left} fill={color} transform={`translate(${left} 0)`}>
                        <path fillRule="evenodd" d={top} />
                        {legs.map((sides) => (
                            <path key={sides[0]} d={leg(sides, slipped ? slip : 0)} />
                        ))}
                    </g>
                );
            })}
        </svg>
    );
};
