import type { ZudokuConfig } from "zudoku";
import tokens from "../../design/tokens.json";

const { dark, light } = tokens.color;

const colors = (side: typeof dark | typeof light, red: string) => ({
  background: side.background.$value,
  foreground: side.text.$value,
  card: side.surface.$value,
  cardForeground: side.text.$value,
  popover: side.surface.$value,
  popoverForeground: side.text.$value,
  primary: side.main.$value,
  primaryForeground: side.onMain.$value,
  secondary: side.surface.$value,
  secondaryForeground: side.text.$value,
  muted: side.surface.$value,
  mutedForeground: side.textDim.$value,
  accent: side.surface.$value,
  accentForeground: side.text.$value,
  destructive: red,
  destructiveForeground: side.onMain.$value,
  border: side.line.$value,
  input: side.line.$value,
  ring: side.main.$value,
  // Zudoku makes cards 4px rounder than this.
  radius: tokens.corner.small.$value,
});

// Zudoku has its own pale greens, one color per parameter and a white background for code.
const corrections = (selector: string, side: typeof dark | typeof light) => `
  ${selector} {
    --color-green-500: ${side.rankUp.$value};
    --color-green-600: ${side.rankUp.$value};
    --color-emerald-600: ${side.rankUp.$value};
  }
  ${selector} .shiki {
    --shiki-light-bg: ${side.surface.$value} !important;
    --shiki-dark-bg: ${side.surface.$value} !important;
  }
  ${selector} [data-linked-param] {
    --param-color: ${side.teal.$value} !important;
    --border-color: ${side.line.$value} !important;
    --background-color: transparent !important;
  }`;

export const syntaxHighlighting: ZudokuConfig["syntaxHighlighting"] = {
  themes: { light: "light-plus", dark: "gruvbox-dark-medium" },
};

export const theme: ZudokuConfig["theme"] = {
  light: colors(light, light.main.$value),
  dark: colors(dark, dark.red.$value),
  fonts: {
    sans: { url: "@fontsource-variable/ibm-plex-sans/index.css", fontFamily: '"IBM Plex Sans Variable", sans-serif' },
    mono: { url: "/src/mono.css", fontFamily: '"IBM Plex Mono", monospace' },
  },
  customCss: `
  h1, h2, h3 { font-family: var(--font-mono); font-weight: 700; }
  ${corrections(":root:root", light)}
  ${corrections(":root.dark", dark)}`,
};
