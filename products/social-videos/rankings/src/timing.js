export const FPS = 60;
// The title is shown first, and the music starts when it breaks up. The last ranking stays for `hold` seconds.
const SCREENS = {
    normal: { music: 2.25, title: 2.6, intro: 3.2, hold: 3.33, outro: 3.6 },
    // The last screen stays long enough for links to other videos on YouTube
    landscape: { music: 2.25, title: 2.6, intro: 3.2, hold: 3.33, outro: 10 },
    short: { music: 1.3, title: 1.6, intro: 2, hold: 1.3, outro: 2.2 },
};
export const screensOf = ({ format = 'normal' }) => SCREENS[format];
export const secondsAround = (data) => {
    const { intro, hold, outro } = screensOf(data);
    return intro + hold + outro;
};
export const SECONDS = { artists: 112, 'artists-portrait': 54, songs: 78, 'hits-portrait': 240, 'eras-portrait': 132 };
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

// `lengths` from landscape.json says how long each leader stays, and can choose another song
export const inLandscape = (data, lengths) => {
    if (!lengths) return { ...data, format: 'landscape' };
    const at = [0];
    const parts = data.parts.map(([week, item], i) => {
        const { leader, seconds, song } = lengths[i];
        if (data.items[item].name !== leader) throw new Error(`landscape.json: expected ${data.items[item].name}, not ${leader}`);
        const next = data.parts[i + 1]?.[0] ?? data.at.length - 1;
        const from = at[week];
        const scale = seconds / (data.at[next] - data.at[week]);
        for (let w = week + 1; w <= next; w++) at[w] = from + (data.at[w] - data.at[week]) * scale;
        return [week, item, song];
    });
    return { ...data, at, parts, format: 'landscape' };
};

const partsByData = new WeakMap();

// Everyone who leads long enough gets a part with an own photo and song. Short changes in between share one.
export const partsOf = (data) => {
    if (partsByData.has(data)) return partsByData.get(data);
    if (data.parts) return data.parts.map(([week, item, song]) => ({ from: data.at[week], leader: data.items[item], song }));
    const shortest = data.shortest ?? 5;
    const end = data.at.at(-1) + 3;
    const leads = [];
    for (let frame = 0; frame <= data.at.at(-1) * FPS; frame++) {
        const leader = leaderAt(data, frame / FPS);
        if (leads.at(-1)?.leader !== leader) leads.push({ leader, from: frame ? frame / FPS : -screensOf(data).intro });
    }
    const groups = [];
    leads.forEach(({ leader, from }, i) => {
        const seconds = (leads[i + 1]?.from ?? end) - from;
        const short = seconds < shortest;
        if (!short || !groups.at(-1)?.short) groups.push({ short, from, seconds: 0, times: new Map() });
        const group = groups.at(-1);
        group.seconds += seconds;
        group.times.set(leader, (group.times.get(leader) ?? 0) + seconds);
    });
    const parts = groups
        .filter(({ seconds }, i) => !i || seconds >= shortest)
        .map(({ from, times }) => ({ from, leader: [...times].reduce((a, b) => (b[1] > a[1] ? b : a))[0] }))
        .filter(({ leader }, i, all) => leader !== all[i - 1]?.leader);
    partsByData.set(data, parts);
    return parts;
};

export const partAt = (data, second) => {
    const parts = partsOf(data);
    const index = parts.findLastIndex(({ from }) => from <= second);
    return { ...parts[index], before: parts[index - 1]?.leader, since: second - parts[index].from };
};
