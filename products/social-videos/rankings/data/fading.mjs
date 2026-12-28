import { entries } from './load.mjs';

const PLACES = 15;
const MONTHLY_LOSS = 0.01;
const CALM_WEEKS = 8;
export const dates = [...new Set(entries.map((entry) => entry.date))];

const average = (values) => {
    const sums = [0];
    for (const value of values) sums.push(sums.at(-1) + value);
    return values.map((_, week) => {
        const from = Math.max(0, week - CALM_WEEKS);
        return (sums[week + 1] - sums[from]) / (week + 1 - from);
    });
};

// Points add up while they come in. Without new points, the score loses a part of it every month.
const history = (weeks, id, { calm, loss }) => {
    const kept = (1 - loss) ** (12 / 52);
    let score = 0;
    const scores = weeks.map((points) => (score = points.has(id) ? score + points.get(id) : score * kept));
    return Array.from({ length: calm }).reduce(average, scores);
};

// `calm` is how often the scores are averaged. More is calmer, but every time adds a delay of a month.
export const fading = ({ idsOf, pointsOf, calm, digits, loss = MONTHLY_LOSS }) => {
    const first = new Map();
    const byDate = Map.groupBy(entries.filter(pointsOf), (entry) => entry.date);
    const weeks = dates.map((date) => {
        const points = new Map();
        for (const entry of byDate.get(date) ?? []) {
            for (const id of idsOf(entry)) {
                points.set(id, (points.get(id) ?? 0) + pointsOf(entry));
                if (!first.has(id)) first.set(id, date);
            }
        }
        return points;
    });
    const all = [...first].map(([id, date]) => ({
        id,
        r: Array(dates.length).fill(PLACES),
        v: history(weeks, id, { calm, loss }),
        decade: Math.floor(date.slice(0, 4) / 10) * 10,
    }));
    dates.forEach((_, week) => {
        const ranking = all.filter(({ v }) => v[week] > 0.5).sort((a, b) => b.v[week] - a.v[week]);
        ranking.slice(0, PLACES).forEach((item, place) => (item.r[week] = place));
    });
    return all
        .filter(({ r }) => r.some((place) => place < PLACES))
        .map((item) => ({ ...item, v: item.v.map((value) => Number(value.toFixed(digits))) }));
};
