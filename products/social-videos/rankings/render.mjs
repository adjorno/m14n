import { bundle } from '@remotion/bundler';
import { renderMedia, renderStill, selectComposition } from '@remotion/renderer';

const [id, output, second] = process.argv.slice(2);
if (!output) throw new Error('Usage: npm run render -- <video> <file.mp4>, or <video> <file.png> <second>');

const browser = process.env.CHROME_PATH
    ? { browserExecutable: process.env.CHROME_PATH, chromeMode: 'chrome-for-testing' }
    : {};
const options = { serveUrl: await bundle({ entryPoint: 'src/index.jsx' }), id, ...browser };
const composition = await selectComposition(options);

if (output.endsWith('.png')) {
    const frame = Math.min(composition.durationInFrames - 1, Math.round(Number(second ?? 0) * composition.fps));
    await renderStill({ ...options, composition, frame, output });
} else {
    let shown = 0;
    await renderMedia({
        ...options,
        composition,
        codec: 'h264',
        crf: Number(process.env.CRF ?? 18),
        ...(process.env.DRAFT ? { everyNthFrame: 2, scale: 2 / 3 } : {}),
        concurrency: Number(process.env.WORKERS ?? 4),
        ...(process.env.RANGE ? { frameRange: process.env.RANGE.split('-').map((x) => x * composition.fps) } : {}),
        muted: true,
        outputLocation: output,
        onProgress: ({ progress }) => {
            if (progress < shown) return;
            console.log(`${Math.round(progress * 100)}%`);
            shown += 0.1;
        },
    });
}
process.exit(0);
