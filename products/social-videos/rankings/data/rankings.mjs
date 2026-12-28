// Every number 1 may take part. With at least 8 weeks, the first 2 years of the alternative chart had no contenders.
const GENRE = { minimum: 1, lead: 2, climb: 2, shortest: 5.5, longest: 6.5 };
// The points fade faster in a short period. With 1% a month, one song would lead for half of the 80s.
const DECADE = { ...GENRE, loss: 0.05, lead: 1.5, seconds: 60 };
// The number 1s of a genre, ranked only by their success in the Hot 100
const CROSSOVER = { ...GENRE, source: '', seconds: 120 };

// `source` is a folder in `export`, see README.md
export const RANKINGS = {
    alternative: { ...GENRE, source: 'alternative', title: 'Alternative hits', seconds: 120 },
    rap: { ...GENRE, source: 'rap', title: 'Hip‑hop hits', seconds: 130 },
    electronic: { ...GENRE, source: 'electronic', title: 'Electronic hits 2013–2026', seconds: 50 },
    rock: { ...GENRE, source: 'rock', title: 'Rock hits 2009–2026', seconds: 60 },
<<<<<<< HEAD
    // The club chart until August 2003, then Dance Airplay
    dance: { ...GENRE, source: 'dance', title: 'Dance hits of all time', seconds: 130 },
=======
    club: { ...GENRE, source: 'club', title: 'Club hits', seconds: 95, to: '2006-12-31' },
>>>>>>> origin/main
    'alternative-crossover': {
        ...CROSSOVER,
        numberOnesOf: 'alternative',
        title: 'Alternative conquers pop',
        subtitle: 'Alternative number 1s in the Hot 100',
        from: '1988-09-10',
    },
    'rap-crossover': {
        ...CROSSOVER,
        numberOnesOf: 'rap',
        title: 'Hip‑hop conquers pop',
        subtitle: 'Hip‑hop number 1s in the Hot 100',
        from: '1989-03-11',
    },
    'dance-crossover': {
        ...CROSSOVER,
<<<<<<< HEAD
        numberOnesOf: ['club', 'electronic', 'dance-airplay'],
        title: 'Dance conquers pop',
        subtitle: 'Dance number 1s in the Hot 100',
=======
        numberOnesOf: 'club',
        title: 'Club conquers pop',
        subtitle: 'Club number 1s in the Hot 100',
>>>>>>> origin/main
        from: '1976-08-28',
    },
    eighties: { ...DECADE, seconds: 100, source: '', title: 'Hits of the 80s', from: '1980-01-01', to: '1989-12-31' },
    nineties: { ...DECADE, source: '', title: 'Hits of the 90s', from: '1990-01-01', to: '1999-12-31' },
    noughties: { ...DECADE, source: '', title: 'Hits of the 2000s', from: '2000-01-01', to: '2009-12-31' },
};
