# M14N design

The single source of truth for how M14N looks and introduces itself. Only the developer site takes over changes by itself, except for texts. For all other products, look up in [Where each part is used](#where-each-part-is-used) what is affected, and create one small issue per product.

New products and videos take their values from here. The exact colors, fonts and corners are in [`tokens.json`](tokens.json).

## Name and texts

| | English | Ukrainian | Russian |
|---|---|---|---|
| Name | M14N | M14N | M14N |
| Full name | Music Malfunction | Music Malfunction | Music Malfunction |
| Slogan | Good music your feed forgot | Not decided yet | Not decided yet |
| One sentence | Hidden gems from any year | Гарна музика, яку не покажуть алгоритми | Забытые и незамеченные песни любых лет |
| Headline for landing pages | Hidden gems your feed won't show you. | Not decided yet | Not decided yet |

- "Music Malfunction" is what M14N stands for. It is a longer form of the name, not a slogan.
- The sentence explains what we do, the slogan does not. Where only one fits, use the sentence. The loading screen of the app shows the slogan.
- Never introduce M14N as a chart list or as the history of charts. The charts are only the raw material. We offer analysis and hidden gems.
- Never name the source of the chart data in public texts. "Hot 100" is fine.

## Logo

<picture><source media="(prefers-color-scheme: dark)" srcset="logo/logo-dark.svg"><img src="logo/logo-light.svg" width="160" alt="The letter M. Two rows in its legs are shifted sideways"></picture> <img src="logo/profile.svg" width="160" alt="The logo in dark ink on amber"> <img src="logo/logo-small.svg" width="64" alt="The simplified logo for small sizes">

The letter M with a malfunction: two rows in the legs are shifted, like on the screen of a hacked computer in a movie.

| File in `logo/` | Use |
|---|---|
| `logo-dark.svg` | On the dark background |
| `logo-light.svg` | On the light background |
| `logo-black.svg`, `logo-white.svg` | Where only one color is possible |
| `logo-small.svg` | 32 pixels and smaller, for example in a browser tab. It has one thick shifted row instead of two |
| `profile.svg` | Profile pictures everywhere. It fits a circle |
| `long-dark.svg`, `long-light.svg`, `long-black.svg`, `long-white.svg` | The long logo, in the same colors |

### The long logo

<picture><source media="(prefers-color-scheme: dark)" srcset="logo/long-dark.svg"><img src="logo/long-light.svg" width="320" alt="M14N. Two rows are shifted in the M, a little less in the 1, and the 4 and the N are whole"></picture>

The signal comes back from left to right: the M is broken, the 1 a little, the 4 and the N are whole. The M is the same as in the short logo.

- **Long:** where there is width, for example videos, the header of a website and banners.
- **Short:** square places, for example profile pictures, app icons and browser tabs.
- Never put both next to each other, and do not write "M14N" next to the long one.

### Rules for both

- Keep a quarter of its height free on all sides.
- Never turn or stretch it, and add no shadow, gradient or outline.
- The top stays whole in the still logo. More cuts make it too busy.

### In motion
Rows of the logo jump sideways with teal and red edges, then it stops as the still logo. This glitch is our signature: 5 pictures of 0.07 seconds each. Use it rarely, for example at the start and the end of a video or when a website opens.

### What cannot be a logo
A new version has to pass all of these:

1. Works in one solid color, flat.
2. At most 3 separate pieces.
3. No line or gap thinner than 1 pixel at a size of 16 pixels.
4. Roughly square, so that it fits a circle.
5. Its weight is at most 3% off center.
6. Not similar to the logo of another brand.

## Colors

One brand with two sides: an old amber monitor and a printed record sleeve.

- **Dark is the face of M14N.** Videos, social media and profile pictures are always dark or amber.
- The app and the developer site offer both and follow the setting of the device.
- What each color is for:

  | Color | Used for |
  |---|---|
  | `text` | Everything to read: song titles, headings, numbers |
  | `textDim` | Artists, dates, labels |
  | `main` | Only what is active or can be pressed: main button, open tab, arrows, "NEW" and "Latest" |
  | `teal` | Links inside text |
  | `rankUp`, `rankDown` | Up and down in a ranking |
  | `red` | Errors |

- The main color is amber on dark and red on light. Amber on paper is too pale to read.
- Text needs a contrast of at least 4.5:1, everything else 3:1. The yellow of the light side is only for areas, never for text.
- Red also means "down" in a ranking. Always add an arrow or a sign, never color alone.
- The colors of the decades are the same everywhere and only for decades.
- Violet is no longer a color of the brand. It was a default, not a decision.
- The buttons of Google and Apple keep the colors these companies prescribe.

## Fonts

| | Font | For |
|---|---|---|
| `title` | IBM Plex Mono, bold | Titles, years, numbers, code |
| `text` | IBM Plex Sans | Everything else, also names of songs and artists because they can be long |

Both are free, support Cyrillic, and all digits of Plex Mono have the same width, so numbers do not jump in videos.

## Shapes

- Small corners, because the logo is angular: `card` for cards and pictures, `small` for bars and small elements.
- Full circles only for people and for round buttons with an icon.

## Videos

- **Start:** the title is large in the center, the long logo small above it. It is silent and the first picture is calm, because the apps use it as the preview. The logo glitches once. After about 2 seconds the title breaks up, the chart appears and the music rises slowly.
- **End:** the long logo is large and glitches, then "Music Malfunction", the website and the account name appear. Show only addresses that work.
- **During the video:** the long logo is under the year. There is no watermark, it would cover names and numbers.
- **Titles** are short and fit in two lines. There is no description, it belongs in the text of the post.
- **Years:** if the data starts after 1990, the title never says "of all time" and contains the years, for example "Rock hits 2009–2026".
- **Corners** are larger than in the apps, because the picture is 1080 pixels wide: `videoCard` for photos, `videoSmall` for bars.

## Where each part is used

The videos and the developer site use this design. The app has its colors and corners, the fonts and icons are missing.

| Product | Name and texts | Logo | Colors and fonts |
|---|---|---|---|
| Website | `website/src/pages/index.astro` | Taken from `design/` when it is built | Taken from `design/` when it is built |
| App | `index.html`, `loading-screen.css`, `strings.xml`, `Config.xcconfig` | `composeApp/icons/`, Android `mipmap-*` and `ic_launcher_*`, iOS icon (missing), icon of the browser tab (missing) | `ui/theme/DesignColors.kt`, `Theme.kt`, `index.html`, `loading-screen.css`, Android `colors.xml` |
| Developer site | `zudoku.config.tsx` | Copied from `design/logo` by every build | Read from `tokens.json` by `src/theme.ts` |
| API description | `OpenApiConfig.kt` | – | – |
| Videos | `rankings/src/Portrait.jsx`, `Landscape.jsx`, `Outro.jsx` | `rankings/src/Logo.jsx`, `Glitch.jsx` | `rankings/src/theme.js` |
| Telegram bot and channels | By hand in Telegram | By hand in Telegram | – |
| TikTok, YouTube, Instagram, X | By hand | By hand | – |
| App stores | By hand | By hand | – |
