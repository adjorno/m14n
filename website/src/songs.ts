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

export const songName = ({ artist, title }: Pick<Song, "artist" | "title">) => `${artist} – ${title}`;
