import BElement from "../../BElement.js";
import { html } from "lit-html";
import { loadCourse, updateCourse, deleteCourse, enrollStudent, withdrawStudent } from "../control/Courses.js";
import { freePlaces } from "../entity/CoursesReducer.js";
import { typeTag, occupancyMeter, withParticipants, initials, hue } from "./Labels.js";
import { arrowLeft, trash, userPlus, users, close, save } from "./Icons.js";
import "./Message.js";

/**
 * Detail view of one course: key figures, participants with enroll and
 * withdraw, change form and delete with confirmation.
 * The router passes :code as attribute.
 */
class Detail extends BElement {

    get code() {
        return this.getAttribute("code");
    }

    connectedCallback() {
        loadCourse(this.code);
        super.connectedCallback();
    }

    extractState({ courses: { course, participants, message } }) {
        return { course, participants, message };
    }

    view() {
        const { course, message } = this.state;
        if (!course) {
            return message ? this.notFound() : this.skeleton();
        }
        return html`
        <header class="page-header">
            <div class="page-title">
                <a class="back" href="/">${arrowLeft}Kursliste</a>
                <p class="eyebrow course-eyebrow"><span class="mono">${course.code}</span>${typeTag(course.type)}</p>
                <h1>${course.title}</h1>
            </div>
        </header>
        ${this.figures(course)}
        <b-course-message></b-course-message>
        <div class="split detail">
            ${this.participantsPanel(course)}
            ${this.settingsPanel(course)}
        </div>
        ${this.confirmation(course)}
        `;
    }

    figures(course) {
        const free = freePlaces(course);
        const limited = course.type === "FWPM";
        const percent = limited ? Math.round(course.participantCount / course.capacity * 100) : null;
        return html`
        <dl class="stats">
            <div><dt>Teilnehmer</dt><dd>${course.participantCount}</dd></div>
            <div><dt>Kapazität</dt><dd>${limited ? course.capacity : html`<span class="unlimited-figure">unbegrenzt</span>`}</dd></div>
            <div><dt>Freie Plätze</dt><dd>${limited ? free : "—"}</dd></div>
            <div class="stat-meter">
                <dt>Auslastung</dt>
                <dd>${limited ? html`${percent}<span class="unit">%</span>${occupancyMeter(course)}` : "—"}</dd>
            </div>
        </dl>`;
    }

    participantsPanel(course) {
        const { participants } = this.state;
        return html`
        <section class="panel" aria-labelledby="participants-heading">
            <header class="panel-header">
                <h2 id="participants-heading">Teilnehmer</h2>
                <span class="panel-count mono" aria-hidden="true">${participants.length}</span>
            </header>
            <form class="enroll" @submit=${event => this.enroll(event)}>
                <div class="field">
                    <label for="enroll-number">Matrikelnummer</label>
                    <input id="enroll-number" name="matriculationNumber" class="mono" required pattern="[0-9]{7}"
                        inputmode="numeric" maxlength="7" autocomplete="off" placeholder="1234567" title="genau 7 Ziffern">
                </div>
                <div class="field">
                    <label for="enroll-name">Name</label>
                    <input id="enroll-name" name="name" required autocomplete="off" placeholder="Duke">
                </div>
                <button type="submit" class="button primary">${userPlus}Einschreiben</button>
            </form>
            ${participants.length === 0 ? html`
            <div class="empty-state compact">
                <span class="empty-icon">${users}</span>
                <h3>Keine Teilnehmer</h3>
                <p>Schreibe den ersten Studenten mit Matrikelnummer und Name ein.</p>
            </div>` : html`
            <ul class="participants" role="list">
                ${participants.map(participant => html`
                <li>
                    <span class="avatar" data-hue="${hue(participant.matriculationNumber)}" aria-hidden="true">${initials(participant.name)}</span>
                    <span class="person">
                        <span class="person-name">${participant.name}</span>
                        <span class="person-number mono">${participant.matriculationNumber}</span>
                    </span>
                    <button type="button" class="icon-button" aria-label="${participant.name} austragen" title="Austragen"
                        @click=${_ => withdrawStudent(course.code, participant)}>${close}</button>
                </li>`)}
            </ul>`}
        </section>`;
    }

    settingsPanel(course) {
        const limited = course.type === "FWPM";
        return html`
        <aside class="panel" aria-labelledby="settings-heading">
            <h2 id="settings-heading">Kurs ändern</h2>
            <form class="stack" @submit=${event => this.update(event)}>
                <div class="field">
                    <label for="edit-title">Titel</label>
                    <input id="edit-title" name="title" required autocomplete="off" .value=${course.title}>
                </div>
                ${limited ? html`
                <div class="field">
                    <label for="edit-capacity">Kapazität</label>
                    <input id="edit-capacity" name="capacity" type="number" class="mono" required min="1" step="1"
                        .value=${String(course.capacity)} aria-describedby="edit-capacity-hint">
                    <small id="edit-capacity-hint">Nicht kleiner als die Teilnehmerzahl ${course.participantCount}</small>
                </div>` : html`
                <p class="hint">Ein Hauptfach hat keine Kapazität. Kürzel und Typ sind unveränderlich.</p>`}
                <button type="submit" class="button">${save}Speichern</button>
            </form>
            <div class="danger-zone">
                <h3>Kurs löschen</h3>
                <p>Entfernt ${course.code} ${withParticipants(course.participantCount)} endgültig.</p>
                <button type="button" class="button danger" @click=${_ => this.querySelector("dialog").showModal()}>${trash}Kurs löschen</button>
            </div>
        </aside>`;
    }

    confirmation(course) {
        return html`
        <dialog class="confirm" aria-labelledby="confirm-title" aria-describedby="confirm-text"
            @close=${({ target }) => this.closed(target)}>
            <form method="dialog">
                <span class="dialog-icon">${trash}</span>
                <h2 id="confirm-title">Kurs ${course.code} löschen?</h2>
                <p id="confirm-text">„${course.title}“ wird ${withParticipants(course.participantCount)} entfernt. Das lässt sich nicht rückgängig machen.</p>
                <div class="form-actions">
                    <button value="cancel" class="button" autofocus>Abbrechen</button>
                    <button value="delete" class="button danger solid">Löschen</button>
                </div>
            </form>
        </dialog>`;
    }

    skeleton() {
        return html`
        <div aria-busy="true">
            <p class="visually-hidden" role="status">Kurs wird geladen</p>
            <div class="page-header" aria-hidden="true">
                <div class="page-title"><span class="skeleton short"></span><span class="skeleton title"></span></div>
            </div>
            <div class="stats" aria-hidden="true">
                ${[1, 2, 3, 4].map(_ => html`<div><span class="skeleton short"></span><span class="skeleton"></span></div>`)}
            </div>
        </div>`;
    }

    notFound() {
        return html`
        <header class="page-header">
            <div class="page-title">
                <a class="back" href="/">${arrowLeft}Kursliste</a>
                <h1>${this.code}</h1>
            </div>
        </header>
        <div class="empty-state error">
            <b-course-message></b-course-message>
            <a class="button" href="/">${arrowLeft}Zur Kursliste</a>
        </div>`;
    }

    update(event) {
        event.preventDefault();
        const form = event.target;
        if (form.reportValidity()) {
            updateCourse(this.code, new FormData(form));
        }
    }

    async enroll(event) {
        event.preventDefault();
        const form = event.target;
        if (form.reportValidity() && await enrollStudent(this.code, new FormData(form))) {
            form.reset();
            form.querySelector("input")?.focus();
        }
    }

    /** @param {HTMLDialogElement} dialog */
    closed(dialog) {
        if (dialog.returnValue === "delete") {
            deleteCourse(this.code);
        }
        dialog.returnValue = "";
    }
}
customElements.define('b-course-detail', Detail);
