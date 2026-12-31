import React from 'react';
import { AbsoluteFill } from 'remotion';
import { Glitch } from './Glitch';
import { Logo } from './Logo';
import { COLOR, heading, titleSize } from './theme';
import { MUSIC } from './timing';

// The first picture is calm, because the apps use it as the preview
export const Intro = ({ second, title }) => {
    return (
        <AbsoluteFill
            style={{ background: COLOR.background, alignItems: 'center', justifyContent: 'center', paddingBottom: 160 }}
        >
            <Glitch
                second={second}
                starts={[0.4, MUSIC]}
                scale={0.5}
                color={COLOR.accent}
                draw={(color, glitching) => <Logo height={84} color={color} slipped={!glitching} />}
            />
            <div style={{ height: 70 }} />
            <Glitch
                second={second}
                starts={[MUSIC]}
                color={COLOR.text}
                draw={(color) => (
                    <div
                        style={{
                            ...heading,
                            width: 960,
                            textAlign: 'center',
                            fontSize: titleSize(title, { normal: 134, long: 94 }),
                            lineHeight: 1.08,
                            letterSpacing: -4,
                            textWrap: 'balance',
                            color,
                        }}
                    >
                        {title}
                    </div>
                )}
            />
        </AbsoluteFill>
    );
};
