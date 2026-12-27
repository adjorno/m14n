export const FPS = 60;
export const INTRO = 1.5;
export const SECONDS = { artists: 112, 'artists-portrait': 54, songs: 78, 'hits-portrait': 180, 'eras-portrait': 120 };
const SWAP = 17;

const clamp = (value, max) => Math.max(0, Math.min(max, value));

export const valueAt = (list, week) => {
    const before = clamp(Math.floor(week), list.length - 1);
    const after = clamp(before + 1, list.length - 1);
    return list[before] + (list[after] - list[before]) * (week - before);
};

// `at` holds the second at which each week is reached
export const weekAt = (at, second) => {
    if (second <= 0) return 0;
    if (second >= at.at(-1)) return at.length - 1;
    let low = 0;
    let high = at.length - 1;
    while (high - low > 1) {
        const middle = (low + high) >> 1;
        if (at[middle] <= second) low = middle;
        else high = middle;
    }
    return low + (second - at[low]) / (at[high] - at[low]);
};

// Spreads every change of places over about half a second
export const placeAt = (places, at, second, swap = SWAP) => {
    let sum = 0;
    let total = 0;
    for (let i = -SWAP; i <= SWAP; i++) {
        const weight = 1 + Math.cos((Math.PI * i) / (SWAP + 1));
        sum += weight * valueAt(places, weekAt(at, second + (i * swap) / SWAP / FPS));
        total += weight;
    }
    return sum / total;
};

export const rowsAt = (data, second, places = 10) => {
    const swap = data.swap ?? SWAP;
    const from = Math.floor(weekAt(data.at, second - (swap + 1) / FPS));
    const to = Math.ceil(weekAt(data.at, second + (swap + 1) / FPS));
    const isShown = ({ r }) => {
        for (let week = from; week <= to; week++) if (r[week] < places) return true;
        return false;
    };
    return data.items
        .filter(isShown)
        .map((item) => ({
            item,
            value: valueAt(item.v, weekAt(data.at, second)),
            place: placeAt(item.r, data.at, second, swap),
        }))
        .filter((row) => row.place < places - 0.02 && row.value > 0);
};

// The artist in the top row of the picture, so the songs change together with the bars
export const leaderAt = (data, second) => {
    const week = Math.floor(weekAt(data.at, second));
    const candidates = data.items.filter((item) => item.r[week] <= 4);
    const places = candidates.map((item) => placeAt(item.r, data.at, second));
    return candidates[places.indexOf(Math.min(...places))];
};

export const stretch = (data, seconds) => ({ ...data, at: data.at.map((x) => (x * seconds) / data.at.at(-1)) });
