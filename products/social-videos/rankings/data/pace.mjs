const SPREAD = 26;
const FINALE_WEEKS = 1190;
const BELL = Array.from({ length: 4 * SPREAD + 1 }, (_, i) => Math.exp(-(((i - 2 * SPREAD) / SPREAD) ** 2) / 2));

const around = (changes, week) => {
    let sum = 0;
    let total = 0;
    BELL.forEach((weight, i) => {
        const change = changes[week + i - 2 * SPREAD];
        if (change === undefined) return;
        sum += weight * change;
        total += weight;
    });
    return sum / total;
};

// Up to three times slower towards the end, because the close finish is the best part
const finale = (week, weeks) => {
    const x = Math.min(1, Math.max(0, (week - weeks + FINALE_WEEKS) / 104));
    return 1 + 2 * x * x * (3 - 2 * x);
};

const cumulative = (durations) => {
    let sum = 0;
    return durations.map((duration) => Number((sum += duration).toFixed(4)));
};

// The second at which each week is reached. Weeks with many changes of places run slower.
export const pace = (items, weeks, seconds) => {
    const changes = Array.from({ length: weeks }, (_, w) =>
        w ? items.filter((x) => x.r[w] !== x.r[w - 1]).length : 0,
    );
    const raw = changes.map((_, w) => (w ? (around(changes, w) + 0.09) ** 0.95 * finale(w, weeks) : 0));
    const total = raw.reduce((a, b) => a + b);
    return cumulative(raw.map((x) => (x * seconds) / total));
};

export const steady = (weeks, seconds) =>
    Array.from({ length: weeks }, (_, w) => Number(((w * seconds) / (weeks - 1)).toFixed(4)));
