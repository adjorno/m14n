import posthog from "posthog-js/dist/module.slim.no-external";

/** Opening any page with "?internal" once marks this browser as ours, "?internal=no" undoes it. */
function isInternal() {
  try {
    const value = new URLSearchParams(location.search).get("internal");
    if (value === "no") localStorage.removeItem("internal");
    else if (value !== null) localStorage.setItem("internal", "yes");
    return localStorage.getItem("internal") !== null;
  } catch {
    return false;
  }
}

function linkKind(link: HTMLAnchorElement) {
  if (link.closest(".listen, .picker")) return "song";
  return link.href.includes("m14n_music") ? "channel" : "other";
}

function countClick({ target }: Event) {
  if (!(target instanceof Element)) return;
  // A click on a song that is playing pauses it.
  const song = target.closest<HTMLElement>("[data-video]:not(.playing)")?.dataset.song;
  if (song) posthog.capture("song played", { song });

  const link = target.closest<HTMLAnchorElement>("a[href]");
  if (!link || link.origin === location.origin) return;
  const name = link.ariaLabel ?? link.textContent?.trim();
  posthog.capture("link clicked", { link: link.href, name, kind: linkKind(link) });
}

function countChoice({ target }: Event) {
  const picker = target instanceof Element && target.closest(".picker");
  if (!picker) return;
  const [genre, year] = [...picker.querySelectorAll("select")].map(({ value }) => value);
  posthog.capture("songs chosen", { genre, year });
}

export function start(projectToken: string) {
  posthog.init(projectToken, {
    api_host: "https://eu.i.posthog.com",
    cookieless_mode: "always",
    person_profiles: "never",
    autocapture: false,
    capture_pageview: false,
    capture_pageleave: false,
    capture_performance: false,
    capture_heatmaps: false,
    capture_dead_clicks: false,
    capture_exceptions: false,
    disable_session_recording: true,
    disable_surveys: true,
    advanced_disable_flags: true,
    disable_external_dependency_loading: true,
  });
  posthog.register({ channel: "website", internal: isInternal() });
  posthog.capture("$pageview");
  document.addEventListener("click", countClick);
  document.addEventListener("change", countChoice);
}
