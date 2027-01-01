import type { Article, Filter } from "./tags";

const files = import.meta.glob<{ url: string; article: Article }>("./pages/blog/[a-z0-9]*.astro", { eager: true });

export const articles = Object.entries(files)
  .map(([file, { url, article }]) => {
    for (const field of ["title", "description", "date"] as const) {
      if (!article?.[field]) throw new Error(`${file} has no ${field}`);
    }
    return { url: `${url}/`, ...article };
  })
  .sort((a, b) => b.date.localeCompare(a.date));

export const genres = [...new Set(articles.flatMap(({ genre }) => genre ?? []))].sort();
export const decades = [...new Set(articles.flatMap(({ decade }) => decade ?? []))].sort();
export const articlesWith = ({ genre, decade }: Filter) =>
  articles.filter((article) => (!genre || article.genre === genre) && (!decade || article.decade === decade));
export const filters: Filter[] = [undefined, ...genres]
  .flatMap((genre) => [undefined, ...decades].map((decade) => ({ genre, decade })))
  .filter((filter) => articlesWith(filter).length > 0);
