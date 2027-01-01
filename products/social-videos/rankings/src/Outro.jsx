import React from 'react';
import { AbsoluteFill, interpolate } from 'remotion';
import { Glitch } from './Glitch';
import { Logo } from './Logo';
import { COLOR, heading } from './theme';

const FADE = { extrapolateLeft: 'clamp', extrapolateRight: 'clamp' };

export const Outro = ({ second, scale = 1 }) => {
    const name = interpolate(second, [0.4, 0.7], [0, 1], FADE);
    const links = interpolate(second, [0.8, 1.1], [0, 1], FADE);
    return (
        <AbsoluteFill style={{ background: COLOR.background, alignItems: 'center', justifyContent: 'center' }}>
            <Glitch
                second={second}
                starts={[0, 1.7]}
                color={COLOR.accent}
                draw={(color, glitching) => <Logo height={200 * scale} color={color} slipped={!glitching} />}
            />
            <div style={{ ...heading, fontSize: 58, color: COLOR.text, marginTop: 56, opacity: name }}>Music Malfunction</div>
            <div style={{ fontSize: 46, lineHeight: 1.5, textAlign: 'center', color: COLOR.dim, marginTop: 110, opacity: links }}>
                m14n.com
                <br />
                @m14n_music
            </div>
        </AbsoluteFill>
    );
};
