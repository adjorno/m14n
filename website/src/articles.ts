import { tagsOf, type Article } from "./tags";

const files = import.meta.glob<{ url: string; article: Article }>("./pages/blog/[a-z0-9]*.astro", { eager: true });

export const articles = Object.entries(files)
  .map(([file, { url, article }]) => {
    for (const field of ["title", "description", "date", "genre", "decade"] as const) {
      if (!article?.[field]) throw new Error(`${file} has no ${field}`);
    }
    return { url: `${url}/`, ...article };
  })
  .sort((a, b) => b.date.localeCompare(a.date));

export const genres = [...new Set(articles.map(({ genre }) => genre))].sort();
export const decades = [...new Set(articles.map(({ decade }) => decade))].sort();
export const articlesWith = (tag?: string) => articles.filter((article) => !tag || tagsOf(article).includes(tag));
