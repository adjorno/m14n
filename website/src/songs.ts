export type Song = {
  year: number;
  title: string;
  artist: string;
  weeks: number;
  best: number;
  chart: string;
  /** The video on YouTube, best the version with the album cover */
  audio: string;
  spotify?: string;
  apple?: string;
  why: string;
};

export const songName = ({ title, artist }: Pick<Song, "title" | "artist">) => `${title} – ${artist}`;
