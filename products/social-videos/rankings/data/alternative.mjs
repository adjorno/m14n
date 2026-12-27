import fs from 'node:fs';
import { greatestHits } from './hits.mjs';

const ALTERNATIVE = { minimum: 1, seconds: 120, climb: 2, lead: 2, shortest: 5.5, longest: 6.5 };

fs.writeFileSync('src/data/alternative.json', JSON.stringify(greatestHits(ALTERNATIVE)));
