import React from 'react';
import { Img, staticFile } from 'remotion';
import photos from './data/photos.json';

// Without an own photo, a collaboration shows its first artist
const PARTNERS = /\s*(?:,|\s\(?(?:featuring|&|and|x|with|\+)\s).*/i;

const photoOf = (leader) => {
    const name = leader && (leader.artist ?? leader.name);
    const file = name && (photos.artists[name] ?? photos.artists[name.replace(PARTNERS, '')]);
    return photos.available.includes(file) && file;
};

const FADE = 1.5;

// The new photo appears slowly on top of the old one
export const Photos = ({ part: { leader, before, since }, style }) => {
    const progress = before ? Math.min(1, since / FADE) : 1;
    const [photo, old] = [photoOf(leader), progress < 1 && photoOf(before)];
    return (
        <>
            {old && <Img src={staticFile(`artists/${old}.jpg`)} style={{ ...style, opacity: photo ? 1 : 1 - progress }} />}
            {photo && <Img src={staticFile(`artists/${photo}.jpg`)} style={{ ...style, opacity: progress }} />}
        </>
    );
};
