export type Article = {
  title: string;
  description: string;
  date: string;
  /** Leave out the genre or the decade if the songs come from several. The article is then only under "All". */
  genre?: string;
  decade?: string;
  /** The address of our post on X about the article. The button "Tell me on X" appears once it is filled in. */
  postOnX?: string;
};

export type Filter = { genre?: string; decade?: string };

const slug = (tag: string) => tag.toLowerCase().replace(/[^a-z0-9]+/g, "-");
export const filterPath = ({ genre, decade }: Filter) => [genre, decade].flatMap((tag) => (tag ? [slug(tag)] : [])).join("/");
export const filterUrl = (filter: Filter) => (filterPath(filter) ? `/blog/${filterPath(filter)}/` : "/blog/");
