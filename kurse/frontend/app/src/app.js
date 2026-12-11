/**
 * Application entry point: route table, active navigation item, keyboard shortcut.
 */
import { initRouter } from "./router.js";
import './course/boundary/Course.js';
import './course/boundary/Add.js';
import './course/boundary/Detail.js';
import './course/boundary/Toast.js';

initRouter(document.querySelector('.view'), [
    { path: '/',              component: 'b-course' },
    { path: '/add',           component: 'b-course-add' },
    { path: '/courses/:code', component: 'b-course-detail' }
]);

/** The navigation link of the current section carries aria-current="page". */
const markCurrentLink = () => {
    const path = location.pathname;
    document.querySelectorAll('nav a').forEach(link => {
        const target = new URL(link.href).pathname;
        const current = target === '/' ? path === '/' || path.startsWith('/courses/') : path.startsWith(target);
        link.toggleAttribute('aria-current', current);
        if (current) link.setAttribute('aria-current', 'page');
    });
};
markCurrentLink();
navigation.addEventListener('navigatesuccess', markCurrentLink);

/** "N" opens the create form — unless the viewer is typing. */
document.addEventListener('keydown', event => {
    const typing = event.target.closest?.('input, textarea, select, [contenteditable]');
    if (event.key.toLowerCase() !== 'n' || typing || event.metaKey || event.ctrlKey || event.altKey) return;
    if (document.querySelector('dialog[open]')) return;
    event.preventDefault();
    navigation.navigate('/add');
});
