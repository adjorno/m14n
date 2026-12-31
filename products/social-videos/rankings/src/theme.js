import { loadFont as loadTitle } from '@remotion/google-fonts/IBMPlexMono';
import { loadFont as loadText } from '@remotion/google-fonts/IBMPlexSans';

const subsets = ['latin', 'latin-ext'];
export const { fontFamily } = loadText('normal', { weights: ['400', '600'], subsets });
export const heading = { fontFamily: loadTitle('normal', { weights: ['700'], subsets }).fontFamily, fontWeight: 700 };

// Long titles are smaller, so they fit in two lines
export const titleSize = (title, { normal, long }) => (title.length > 25 ? long : normal);

export const COLOR = { background: '#15100A', text: '#FFF3DC', dim: '#CDBFA6', grid: '#3A2E1C', accent: '#FFB000' };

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

export const numbers = { ...heading, fontVariantNumeric: 'tabular-nums' };

export const shorten = (text, max) => (text.length <= max ? text : text.slice(0, max - 1).trimEnd() + '…');
