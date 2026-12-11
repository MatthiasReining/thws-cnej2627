import BElement from "../../BElement.js";
import { html } from "lit-html";
import { apiBase } from "../../app.config.js";
import { loadCourses, filterCourses } from "../control/Courses.js";
import { visibleCourses, statistics } from "../entity/CoursesReducer.js";
import { typeTag, occupancyMeter } from "./Labels.js";
import { plus, book, refresh, chevronRight } from "./Icons.js";
import "./Message.js";

const FILTERS = [
    { value: "ALLE", label: "Alle", count: stats => stats.courses },
    { value: "FWPM", label: "FWPM", count: stats => stats.fwpm },
    { value: "HAUPTFACH", label: "Hauptfach", count: stats => stats.mainSubjects }
];

const EMPTY_FILTER = { FWPM: "Keine FWPM vorhanden", HAUPTFACH: "Keine Hauptfächer vorhanden" };

/**
 * The course list with key figures and a type filter — the module's entry point.
 */
class Course extends BElement {

    connectedCallback() {
        loadCourses();
        super.connectedCallback();
    }

    extractState({ courses }) {
        const { filter, list, loading, message } = courses;
        return { filter, loading, message, list: visibleCourses(courses), stats: statistics(list) };
    }

    view() {
        return html`
        <header class="page-header">
            <div class="page-title">
                <p class="eyebrow">Übersicht</p>
                <h1>Kursliste</h1>
                <p class="lead">FWPM und Hauptfächer mit Kapazität und Belegung.</p>
            </div>
            <a class="button primary" href="/add">${plus}Neuer Kurs</a>
        </header>
        ${this.state.message ? this.unreachable() : this.overview()}
        `;
    }

    overview() {
        const { stats, loading } = this.state;
        const pending = loading && stats.courses === 0;
        const figure = value => pending ? html`<span class="skeleton"></span>` : value;
        if (!pending && stats.courses === 0) {
            return this.empty();
        }
        return html`
        <dl class="stats">
            <div><dt>Kurse</dt><dd>${figure(stats.courses)}</dd></div>
            <div><dt>FWPM</dt><dd>${figure(stats.fwpm)}</dd></div>
            <div><dt>Hauptfächer</dt><dd>${figure(stats.mainSubjects)}</dd></div>
            <div><dt>Einschreibungen</dt><dd>${figure(stats.enrollments)}</dd></div>
        </dl>
        ${pending ? this.skeleton() : html`
            ${this.toolbar()}
            ${this.state.list.length === 0 ? this.emptyFilter() : this.table()}`}
        `;
    }

    toolbar() {
        const { filter, stats } = this.state;
        return html`
        <div class="toolbar">
            <fieldset class="segmented">
                <legend class="visually-hidden">Typ</legend>
                ${FILTERS.map(({ value, label, count }) => html`
                <label>
                    <input type="radio" name="filter" value="${value}" .checked=${filter === value}
                        @change=${({ target }) => filterCourses(target.value)}>
                    ${label} <span class="segment-count">${count(stats)}</span>
                </label>`)}
            </fieldset>
        </div>`;
    }

    table() {
        return html`
        <div role="table" aria-label="Kurse" class="course-table">
            <div role="rowgroup" class="course-table-head">
                <div role="row">
                    <span role="columnheader">Kürzel</span>
                    <span role="columnheader">Titel</span>
                    <span role="columnheader">Typ</span>
                    <span role="columnheader">Belegung</span>
                </div>
            </div>
            <div role="rowgroup">
            ${this.state.list.map(course => html`
                <div role="row" class="course-row">
                    <span role="cell" class="code"><a href="/courses/${encodeURIComponent(course.code)}">${course.code}</a></span>
                    <span role="cell" class="title">${course.title}</span>
                    <span role="cell">${typeTag(course.type)}</span>
                    <span role="cell" class="occupancy">${this.occupancy(course)}</span>
                    <span class="row-chevron" aria-hidden="true">${chevronRight}</span>
                </div>
            `)}
            </div>
        </div>`;
    }

    occupancy(course) {
        if (course.type !== "FWPM") {
            return html`<span class="figure">${course.participantCount}</span><span class="unlimited">unbegrenzt</span>`;
        }
        return html`<span class="figure">${course.participantCount} <span class="of">/ ${course.capacity}</span></span>${occupancyMeter(course)}`;
    }

    skeleton() {
        return html`
        <div class="course-table" aria-busy="true">
            <p class="visually-hidden" role="status">Kurse werden geladen</p>
            ${[1, 2, 3, 4].map(_ => html`
            <div class="course-row skeleton-row" aria-hidden="true">
                <span class="skeleton"></span><span class="skeleton"></span><span class="skeleton"></span><span class="skeleton"></span>
            </div>`)}
        </div>`;
    }

    empty() {
        return html`
        <div class="empty-state">
            <span class="empty-icon">${book}</span>
            <h2>Keine Kurse vorhanden</h2>
            <p>Lege das erste FWPM oder Hauptfach an. Mit der Taste <kbd>N</kbd> geht es noch schneller.</p>
            <a class="button primary" href="/add">${plus}Ersten Kurs anlegen</a>
        </div>`;
    }

    emptyFilter() {
        return html`
        <div class="empty-state compact">
            <h2>${EMPTY_FILTER[this.state.filter]}</h2>
            <p>Wähle einen anderen Typ oder lege einen neuen Kurs an.</p>
        </div>`;
    }

    unreachable() {
        return html`
        <div class="empty-state error">
            <b-course-message></b-course-message>
            <p>Läuft das Backend unter <code>${apiBase}</code>?</p>
            <button type="button" class="button" @click=${_ => loadCourses()}>${refresh}Erneut versuchen</button>
        </div>`;
    }
}
customElements.define('b-course', Course);
