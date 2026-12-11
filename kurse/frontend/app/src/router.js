/**
 * Minimal, standards-based client-side router.
 * URLPattern matches routes and the Navigation API intercepts same-origin
 * navigations (link clicks, back / forward) with built-in focus and scroll handling.
 * Named path parameters (e.g. /courses/:code) are passed to the routed
 * component as attributes.
 * Non-matching URLs fall through to regular browser navigation.
 * Reloads are never intercepted — reload means reload.
 * Route changes cross-fade with the View Transitions API where the browser
 * supports it and the viewer has not asked for reduced motion.
 */
const reducedMotion = matchMedia('(prefers-reduced-motion: reduce)');

export const initRouter = (outlet, routeConfig) => {
    const routes = routeConfig.map(({ path, component }) => ({
        pattern: new URLPattern({ pathname: path }),
        component
    }));

    const render = url => {
        const match = routes
            .map(({ pattern, component }) => ({ result: pattern.exec(url), component }))
            .find(({ result }) => result);
        if (!match) return false;
        const routeComponent = document.createElement(match.component);
        Object.entries(match.result.pathname.groups)
            .filter(([, value]) => value !== undefined)
            .forEach(([name, value]) => routeComponent.setAttribute(name, value));
        outlet.replaceChildren(routeComponent);
        return true;
    };

    const transitionTo = url => {
        if (!document.startViewTransition || reducedMotion.matches) return render(url);
        return document.startViewTransition(() => render(url)).finished;
    };

    navigation.addEventListener('navigate', event => {
        if (!event.canIntercept || event.hashChange || event.downloadRequest) return;
        if (event.navigationType === 'reload') return;
        const url = new URL(event.destination.url);
        if (!routes.some(({ pattern }) => pattern.test(url))) return;
        event.intercept({ handler: () => transitionTo(url) });
    });

    render(new URL(location.href));
}
