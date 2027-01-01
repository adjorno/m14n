// Puts songs into a finished video, only for watching it yourself. See README.md.
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { getVideoMetadata, RenderInternals } from '@remotion/renderer';
import { inLandscape, partsOf, screensOf, SECONDS, stretch } from './src/timing.js';

const RATE = 44100;
const FADE = 1;
const FIRST_FADE = 3;
const LOUDNESS = 0.2;

const [id, ...paths] = process.argv.slice(2);
const [video, folder, output] = paths.map((x) => path.resolve(x));
if (!output) {
    throw new Error('Usage: npm run music -- <video> <video.mp4> <folder with songs> <new video.mp4>');
}
const temporary = fs.mkdtempSync(path.join(os.tmpdir(), 'm14n-music-'));

const ffmpeg = (...args) =>
    RenderInternals.callFf({
        bin: 'ffmpeg',
        args: ['-y', '-loglevel', 'error', ...args],
        indent: false,
        logLevel: 'error',
        binariesDirectory: null,
        cancelSignal: undefined,
    });

const readSong = async (file) => {
    const wav = path.join(temporary, 'song.wav');
    await ffmpeg('-i', file, '-vn', '-c:a', 'pcm_s16le', '-ac', '2', '-ar', String(RATE), wav);
    const bytes = fs.readFileSync(wav);
    const start = bytes.indexOf('data') + 8;
    return Float32Array.from(
        { length: (bytes.length - start) >> 1 },
        (_, i) => bytes.readInt16LE(start + i * 2) / 32768,
    );
};

const writeWav = (file, samples) => {
    const bytes = Buffer.alloc(44 + samples.length * 2);
    bytes.write('RIFF', 0);
    bytes.writeUInt32LE(36 + samples.length * 2, 4);
    bytes.write('WAVEfmt ', 8);
    bytes.writeUInt32LE(16, 16);
    bytes.writeUInt16LE(1, 20);
    bytes.writeUInt16LE(2, 22);
    bytes.writeUInt32LE(RATE, 24);
    bytes.writeUInt32LE(RATE * 4, 28);
    bytes.writeUInt16LE(4, 32);
    bytes.writeUInt16LE(16, 34);
    bytes.write('data', 36);
    bytes.writeUInt32LE(samples.length * 2, 40);
    samples.forEach((sample, i) => bytes.writeInt16LE(Math.round(Math.tanh(sample) * 32767), 44 + i * 2));
    fs.writeFileSync(file, bytes);
};

const volume = (song, start, seconds) => {
    const part = song.subarray(start * RATE * 2, Math.ceil(start + seconds) * RATE * 2);
    const average = part.reduce((sum, sample) => sum + sample ** 2, 0) / (part.length || 1);
    return Math.min(4, LOUDNESS / Math.sqrt(average || 1));
};

const add = (mix, song, start, { from, to }, length, fadeIn) => {
    const seconds = Math.min(to + FADE, length) - from;
    const gain = volume(song, start, seconds);
    const fadeOut = to >= length ? 2 * FADE : FADE;
    const offset = Math.floor(from * RATE);
    const first = Math.floor(start * RATE);
    for (let i = 0; i < seconds * RATE && offset + i < mix.length / 2; i++) {
        const time = i / RATE;
        const fade = Math.max(0, Math.min(1, time / fadeIn, (seconds - time) / fadeOut));
        for (const side of [0, 1]) mix[(offset + i) * 2 + side] += gain * fade * (song[(first + i) * 2 + side] ?? 0);
    }
};

// macOS can store letters such as é as two characters
const sameName = (a, b) => a.normalize() === b.normalize();

const inSeconds = (time) => time.split(':').reduce((sum, part) => sum * 60 + Number(part), 0);

const { durationInSeconds: length } = await getVideoMetadata(video);
const ranking = id.replace(/-(portrait|tiktok)$/, '');
const source = new URL(`src/data/${ranking}.json`, import.meta.url);
const numbers = JSON.parse(fs.readFileSync(source));
const landscape = JSON.parse(fs.readFileSync(new URL('landscape.json', import.meta.url)));
const isPortrait = ranking !== id;
const seconds = SECONDS[id.replace('-tiktok', '-portrait')];
const stretched = seconds ? stretch(numbers, seconds) : numbers;
const data = isPortrait ? stretched : inLandscape(stretched, landscape[id]);
const mix = new Float32Array(Math.ceil(length * RATE) * 2);
const files = fs.readdirSync(folder);
const songs = JSON.parse(fs.readFileSync(new URL('songs.json', import.meta.url)));

const screens = screensOf(data);
const { intro } = screens;
const played = new Map();
const parts = partsOf(data);
for (const [i, { leader, from, song }] of parts.entries()) {
    const chosen = song ?? landscape[ranking]?.[i]?.song;
    const part = { name: leader.name, from: i ? intro + from : screens.music, to: i + 1 < parts.length ? intro + parts[i + 1].from : length };
    const time = `${part.name}: ${part.from.toFixed(1)} to ${part.to.toFixed(1)} s`;
    const choice = songs.find(({ name, song }) => (leader.artist ? song : name) === part.name && (!chosen || song === chosen));
    const file = choice && files.find((x) => sameName(path.parse(x).name, choice.file ?? `${choice.name} - ${choice.song}`));
    if (!file) {
        console.log(`${time}, ${choice ? `no file "${choice.name} - ${choice.song}"` : 'not in songs.json'}`);
        continue;
    }
    // A song that comes back continues where it stopped
    const start = played.get(choice.song) ?? inSeconds(choice.start);
    add(mix, await readSong(path.join(folder, file)), start, part, length, i ? FADE : FIRST_FADE);
    played.set(choice.song, start + part.to - part.from);
    console.log(`${time}, ${choice.song} from second ${start.toFixed(1)}`);
}

const sound = path.join(temporary, 'mix.wav');
writeWav(sound, mix);
await ffmpeg(
    '-i',
    video,
    '-i',
    sound,
    '-map',
    '0:v',
    '-map',
    '1:a',
    '-c:v',
    'copy',
    '-c:a',
    'aac',
    '-b:a',
    '384k',
    '-movflags',
    '+faststart',
    output,
);
fs.rmSync(temporary, { recursive: true });
