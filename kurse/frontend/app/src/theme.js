/*
 * Theme switch: "system", "light" or "dark".
 * A classic (non-module) script loaded in <head>, so data-theme is set before
 * the first paint — no flash of the wrong theme. The choice is a per-viewer
 * convenience in localStorage; course data is never stored in the browser.
 */
(() => {
    const KEY = "kurse.theme";
    const system = matchMedia("(prefers-color-scheme: dark)");

    const preference = () => {
        try {
            return localStorage.getItem(KEY) ?? "system";
        } catch {
            return "system";
        }
    };

    const apply = () => {
        const choice = preference();
        const dark = choice === "dark" || (choice === "system" && system.matches);
        document.documentElement.dataset.theme = dark ? "dark" : "light";
    };

    const choose = choice => {
        try {
            localStorage.setItem(KEY, choice);
        } catch {
            // private mode: the choice lasts for this page only
        }
        apply();
    };

    apply();
    system.addEventListener("change", apply);

    document.addEventListener("DOMContentLoaded", () => {
        const current = document.querySelector(`input[name="theme"][value="${preference()}"]`);
        if (current) current.checked = true;
        document.querySelectorAll('input[name="theme"]')
            .forEach(input => input.addEventListener("change", ({ target }) => choose(target.value)));
    });
})();
