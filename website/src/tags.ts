export type Article = {
  title: string;
  description: string;
  date: string;
  genre: string;
  decade: string;
  /** The address of our post on X about the article. The button "Tell me on X" appears once it is filled in. */
  postOnX?: string;
};

export const tagsOf = ({ genre, decade }: Article) => [genre, decade];
export const tagUrl = (tag: string) => `/blog/${tag.toLowerCase().replace(/[^a-z0-9]+/g, "-")}/`;
