// Puts songs into a finished video, only for watching it yourself. See README.md.
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { getVideoMetadata, RenderInternals } from '@remotion/renderer';
import { FPS, INTRO, leaderAt, SECONDS, stretch } from './src/timing.js';

const RATE = 44100;
const SHORTEST = 5;
const FADE = 1;
const LOUDNESS = 0.14;

const [id, ...paths] = process.argv.slice(2);
const [video, folder, output] = paths.map((x) => path.resolve(x));
if (!output || !SECONDS[id]) {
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

const duration = ({ from, to }) => to - from;

// The one who leads for most of the time
const longest = (parts) => {
    const total = (name) => parts.filter((part) => part.name === name).reduce((sum, part) => sum + duration(part), 0);
    return parts.map((part) => part.name).reduce((best, name) => (total(name) > total(best) ? name : best));
};

// Everyone who leads long enough gets a song. Short changes in between share one, so that there is always music.
const slots = (data, length) => {
    const starts = [];
    for (let frame = 0; frame <= data.at.at(-1) * FPS; frame++) {
        const { name } = leaderAt(data, frame / FPS);
        if (starts.at(-1)?.name !== name) starts.push({ name, from: frame ? INTRO + frame / FPS : 0 });
    }
    const groups = [];
    for (const [i, start] of starts.entries()) {
        const part = { ...start, to: starts[i + 1]?.from ?? length };
        const short = duration(part) < SHORTEST;
        if (short && groups.at(-1)?.short) groups.at(-1).parts.push(part);
        else groups.push({ short, parts: [part] });
    }
    return groups.map(({ parts }) => ({ name: longest(parts), from: parts[0].from, to: parts.at(-1).to }));
};

const add = (mix, song, start, { from, to }, length) => {
    const seconds = Math.min(to + FADE, length) - from;
    const gain = volume(song, start, seconds);
    const fadeOut = to >= length ? 2 * FADE : FADE;
    const offset = Math.floor(from * RATE);
    const first = Math.floor(start * RATE);
    for (let i = 0; i < seconds * RATE && offset + i < mix.length / 2; i++) {
        const time = i / RATE;
        const fade = Math.max(0, Math.min(1, time / FADE, (seconds - time) / fadeOut));
        for (const side of [0, 1]) mix[(offset + i) * 2 + side] += gain * fade * (song[(first + i) * 2 + side] ?? 0);
    }
};

const inSeconds = (time) => time.split(':').reduce((sum, part) => sum * 60 + Number(part), 0);

const { durationInSeconds: length } = await getVideoMetadata(video);
const source = new URL(`src/data/${id.split('-')[0]}.json`, import.meta.url);
const data = stretch(JSON.parse(fs.readFileSync(source)), SECONDS[id]);
const mix = new Float32Array(Math.ceil(length * RATE) * 2);
const files = fs.readdirSync(folder);
const songs = JSON.parse(fs.readFileSync(new URL('songs.json', import.meta.url)));

const played = new Map();
for (const part of slots(data, length)) {
    const time = `${part.name}: ${part.from.toFixed(1)} to ${part.to.toFixed(1)} s`;
    const choice = songs.find(({ name }) => name === part.name);
    const file = choice && files.find((x) => path.parse(x).name === `${choice.name} - ${choice.song}`);
    if (!file) {
        console.log(`${time}, ${choice ? `no file "${choice.name} - ${choice.song}"` : 'not in songs.json'}`);
        continue;
    }
    // A song that comes back continues where it stopped
    const start = played.get(part.name) ?? inSeconds(choice.start);
    add(mix, await readSong(path.join(folder, file)), start, part, length);
    played.set(part.name, start + duration(part));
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
    '192k',
    '-movflags',
    '+faststart',
    output,
);
fs.rmSync(temporary, { recursive: true });
