import React from 'react';
import { AbsoluteFill, Img, staticFile } from 'remotion';
import { Logo } from './Logo';
import { COLOR, fontFamily, heading, numbers } from './theme';

const HEIGHT = 480;
const YEAR = { position: 'absolute', bottom: 0, width: '100%', paddingTop: 60, textAlign: 'center' };

// Moves the photo so that the face is in the middle, but never shows an empty edge
const shift = (size, middle, face) => `clamp(${size}px - 100%, ${middle}px - ${face}%, 0px)`;

const Face = ({ photo, year, x, y, zoom, width }) => (
    <div style={{ position: 'relative', width, height: HEIGHT, overflow: 'hidden' }}>
        <Img
            src={staticFile(`artists/${photo}.jpg`)}
            style={{
                width: width * zoom,
                maxWidth: 'none',
                transform: `translate(${shift(width, width / 2, x)}, ${shift(HEIGHT, HEIGHT * 0.42, y)})`,
            }}
        />
        <div style={{ ...YEAR, background: 'linear-gradient(transparent, #15100AE6)' }}>
            <div style={{ ...numbers, fontSize: 68, lineHeight: '84px' }}>{year}</div>
        </div>
    </div>
);

// The picture that YouTube shows before the video starts. YouTube covers the bottom right corner with the length.
export const Preview = ({ title, faces }) => {
    const gap = 8;
    const width = (1280 - gap * (faces.length - 1)) / faces.length;
    return (
        <AbsoluteFill style={{ background: COLOR.background, color: COLOR.text, fontFamily }}>
            <div style={{ display: 'flex', gap }}>
                {faces.map((face) => (
                    <Face key={face.photo} {...face} width={width} />
                ))}
            </div>
            <div style={{ position: 'absolute', left: 48, top: HEIGHT, width: 940, height: 240, display: 'flex', alignItems: 'center' }}>
                <div style={{ ...heading, fontSize: 84, lineHeight: 1.12, letterSpacing: -2, textWrap: 'balance' }}>{title}</div>
            </div>
            <Logo height={60} color={COLOR.accent} style={{ position: 'absolute', right: 48, top: 512 }} />
        </AbsoluteFill>
    );
};
