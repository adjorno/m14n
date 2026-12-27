import { loadFont } from '@remotion/google-fonts/Inter';

export const { fontFamily } = loadFont('normal', { weights: ['400', '600', '800'], subsets: ['latin', 'latin-ext'] });

export const COLOR = { background: '#140F23', text: '#ECE6F0', dim: '#CAC4D0', grid: '#2C2040', accent: '#B388FF' };

export const DECADE = {
    1950: '#3987e5',
    1960: '#d95926',
    1970: '#199e70',
    1980: '#c98500',
    1990: '#d55181',
    2000: '#008300',
    2010: '#9085e9',
    2020: '#e66767',
};

export const numbers = { fontWeight: 800, fontVariantNumeric: 'tabular-nums' };

export const shorten = (text, max) => (text.length <= max ? text : text.slice(0, max - 1).trimEnd() + '…');
