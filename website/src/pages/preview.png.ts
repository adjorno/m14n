import { readFile } from "node:fs/promises";
import satori from "satori";
import sharp from "sharp";
import wawoff2 from "wawoff2";
import logo from "../../../design/logo/long-dark.svg?raw";
import tokens from "../../../design/tokens.json";

const { background, text } = tokens.color.dark;

const box = (style: object, children: unknown) => ({ type: "div", props: { style: { display: "flex", ...style }, children } });

// The picture that Telegram, X or WhatsApp show next to a link
export async function GET() {
  // The picture tool cannot read WOFF2
  const font = await wawoff2.decompress(await readFile("node_modules/@fontsource/ibm-plex-mono/files/ibm-plex-mono-latin-700-normal.woff2"));
  const image = { type: "img", props: { src: `data:image/svg+xml;base64,${btoa(logo)}`, width: 261, height: 60 } };
  const svg = await satori(
    box(
      { width: "100%", height: "100%", boxSizing: "border-box", padding: 80, flexDirection: "column", justifyContent: "space-between", background: background.$value },
      [image, box({ color: text.$value, fontSize: 104, lineHeight: 1.06, letterSpacing: -3, maxWidth: 800 }, "Good music your feed forgot")],
    ) as never,
    { width: 1200, height: 630, fonts: [{ name: "IBM Plex Mono", data: font, weight: 700 }] },
  );
  return new Response(new Uint8Array(await sharp(Buffer.from(svg)).png().toBuffer()));
}
