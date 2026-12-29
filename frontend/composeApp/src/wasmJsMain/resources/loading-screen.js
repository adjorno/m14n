(function () {
    'use strict';

    const FIRST_YEAR = 1958;
    const THIS_YEAR = new Date().getFullYear();
    const DECADES = {
        1950: '#3987e5', 1960: '#d95926', 1970: '#199e70', 1980: '#c98500',
        1990: '#d55181', 2000: '#008300', 2010: '#9085e9', 2020: '#e66767',
    };
    // The same glitch as in the videos. Each picture moves some rows: from, to (percent of the height), pixels
    const GLITCH = [
        [[10, 24, 25], [55, 68, -32]],
        [[0, 12, -21], [35, 52, 28], [80, 92, 18]],
        [[22, 34, 39], [60, 76, -21]],
        [[8, 20, -14], [48, 60, 42], [84, 100, -18]],
        [[40, 56, -28], [70, 88, 21]],
    ];
    const GLITCH_STEP = 70;
    const FINISH_TIME = 350;
    const FADE_TIME = 300;

    const screen = document.createElement('div');
    screen.id = 'loading-screen';
    screen.setAttribute('role', 'status');
    screen.setAttribute('aria-label', 'M14N is loading');
    screen.innerHTML = `
        <div class="loading-logo"><div></div></div>
        <p class="loading-sentence">Good music your feed forgot</p>
        <div class="loading-decades" aria-hidden="true"></div>
        <div class="loading-year" aria-hidden="true">${FIRST_YEAR}</div>
    `;
    document.body.prepend(screen);
    const logo = screen.querySelector('.loading-logo');
    const year = screen.querySelector('.loading-year');

    const decades = Object.entries(DECADES).map(([start, color]) => {
        const from = Math.max(Number(start), FIRST_YEAR);
        const to = Math.min(Number(start) + 10, THIS_YEAR + 1);
        const bar = document.createElement('div');
        bar.style.flex = to - from;
        bar.style.setProperty('--decade', color);
        screen.querySelector('.loading-decades').append(bar);
        return { from, to, bar };
    });

    function show(progress) {
        const position = FIRST_YEAR + progress * (THIS_YEAR + 1 - FIRST_YEAR);
        year.textContent = Math.min(Math.floor(position), THIS_YEAR);
        decades.forEach(({ from, to, bar }) => {
            bar.style.setProperty('--filled', Math.min(Math.max((position - from) / (to - from), 0), 1));
        });
    }

    function glitch(step = 0) {
        const rows = GLITCH[step] ?? [];
        const layers = rows.flatMap(([from, to, move]) =>
            [['--background', 0], ['--glitch-left', move + 5], ['--glitch-right', move - 5], ['--main', move]]
                .map(([color, x]) => {
                    const layer = document.createElement('div');
                    layer.style.cssText = `background: var(${color}); clip-path: inset(${from}% -5% ${100 - to}% -5%);
                        transform: translateX(${x}px);${color === '--background' ? 'mask: none;' : ''}`;
                    return layer;
                }));
        logo.replaceChildren(logo.firstElementChild, ...layers);
        if (step < GLITCH.length) setTimeout(glitch, GLITCH_STEP, step + 1);
    }

    const start = performance.now();
    let progress = 0;
    let finish = null;

    // The browser does not say how much is left. The years slow down and wait for the app before they reach today.
    function tick(now) {
        if (finish) {
            const part = Math.min((now - finish.time) / FINISH_TIME, 1);
            show(finish.progress + (1 - finish.progress) * part);
            if (part === 1) {
                screen.classList.add('done');
                return;
            }
        } else {
            progress = 0.97 * (1 - Math.exp(-Math.max(now - start, 0) / 3500));
            show(progress);
        }
        requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);

    if (!matchMedia('(prefers-reduced-motion: reduce)').matches) setTimeout(glitch, 400);

    window.finishLoadingScreen = () => {
        finish = { time: performance.now(), progress };
        setTimeout(() => screen.remove(), FINISH_TIME + FADE_TIME);
    };
})();
