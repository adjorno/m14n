import { partsOf, weekAt } from '../src/timing.js';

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

const soften = (values, spread) =>
    values.map((_, week) => {
        let sum = 0;
        let total = 0;
        for (let i = -3 * spread; i <= 3 * spread; i++) {
            if (values[week + i] === undefined) continue;
            const weight = Math.exp(-((i / spread) ** 2) / 2);
            sum += weight * values[week + i];
            total += weight;
        }
        return sum / total;
    });

// Slow while a future number 1 climbs, faster in between
export const slowClimbs = (items, weeks, seconds, climb) => {
    const needed = Array(weeks).fill(0);
    for (const { r } of items) {
        let start = null;
        for (let week = 1; week < weeks; week++) {
            if (r[week] >= 10) start = null;
            else if (r[week - 1] >= 10) start = Math.max(1, week - 2);
            if (r[week] !== 0 || start === null) continue;
            const end = Math.min(weeks - 1, week + 2);
            for (let i = start; i <= end; i++) needed[i] = Math.max(needed[i], climb / (end - start + 1));
            start = null;
        }
    }
    const soft = soften(needed, 3).with(0, 0);
    const rest = (seconds - soft.reduce((a, b) => a + b)) / (weeks - 1);
    if (rest <= 0.008) throw new Error('The climbs need more time than the video has');
    return cumulative(soft.map((duration, week) => (week ? duration + rest : 0)));
};

// Long leads run faster, so nobody stays at number 1 for too long
export const shortLeads = (items, weeks, seconds) => {
    const leaders = Array.from({ length: weeks }, (_, week) => items.findIndex(({ r }) => r[week] === 0));
    const speeds = [];
    while (speeds.length < weeks) {
        const next = leaders.findIndex((leader, week) => week > speeds.length && leader !== leaders[speeds.length]);
        const length = (next < 0 ? weeks : next) - speeds.length;
        speeds.push(...Array(length).fill(Math.max(length, 20) ** -0.5));
    }
    const soft = soften(speeds, 12).with(0, 0);
    const total = soft.reduce((a, b) => a + b);
    return cumulative(soft.map((x) => (x * seconds) / total));
};

// Every part of the video lasts between `shortest` and `longest` seconds. Songs in `withoutPart` lead without an own one.
export const evenParts = (data, shortest, longest, withoutPart = []) => {
    const weeks = data.at.length;
    const found = partsOf(data).filter(({ leader }) => !withoutPart.includes(leader.name));
    const starts = found.map(({ from }) => Math.floor(weekAt(data.at, from)));
    const parts = starts.map((from, i) => ({ from, to: starts[i + 1] ?? weeks - 1 }));
    const secondsOf = (at, { from, to }) => at[to] - at[from];
    const wanted = parts.map((part) => Math.min(longest, Math.max(shortest, secondsOf(data.at, part))));
    let { at } = data;
    for (let round = 0; round < 40; round++) {
        const factors = Array(weeks).fill(1);
        parts.forEach((part, i) => factors.fill(wanted[i] / secondsOf(at, part), part.from + 1, part.to + 1));
        const soft = soften(factors, 10);
        at = cumulative(at.map((second, week) => (week ? (second - at[week - 1]) * soft[week] : 0)));
    }
    return { at, parts: found.map(({ leader }, i) => [starts[i], data.items.indexOf(leader)]) };
};
