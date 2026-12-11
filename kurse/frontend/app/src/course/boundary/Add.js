import BElement from "../../BElement.js";
import { html } from "lit-html";
import { createCourse, draftChanged, resetDraft } from "../control/Courses.js";
import { typeTag, occupancyMeter } from "./Labels.js";
import { arrowLeft, plus } from "./Icons.js";
import "./Message.js";

/**
 * Form to create a course, next to a live preview of the new row.
 * The inputs are not bound to the store, so they keep the entered values
 * when the backend rejects the course; every keystroke still flows into
 * the draft (temporal cache) that the preview renders.
 */
class Add extends BElement {

    connectedCallback() {
        resetDraft();
        super.connectedCallback();
    }

    extractState({ courses: { draft } }) {
        return draft;
    }

    view() {
        const fwpm = this.state.type === "FWPM";
        return html`
        <header class="page-header">
            <div class="page-title">
                <a class="back" href="/">${arrowLeft}Kursliste</a>
                <h1>Neuer Kurs</h1>
                <p class="lead">Ein FWPM hat eine Kapazität, ein Hauptfach ist unbegrenzt.</p>
            </div>
        </header>
        <div class="split">
            <form class="panel stack" @submit=${event => this.create(event)} @input=${event => this.changed(event)}>
                <fieldset class="choices">
                    <legend>Typ</legend>
                    <label class="choice">
                        <input type="radio" name="type" value="FWPM" ?checked=${fwpm}>
                        <span class="choice-title">FWPM</span>
                        <span class="choice-hint">Wahlpflichtmodul mit Platzbegrenzung</span>
                    </label>
                    <label class="choice">
                        <input type="radio" name="type" value="HAUPTFACH" ?checked=${!fwpm}>
                        <span class="choice-title">Hauptfach</span>
                        <span class="choice-hint">Pflichtfach ohne Platzbegrenzung</span>
                    </label>
                </fieldset>
                <div class="field-row">
                    <div class="field">
                        <label for="course-code">Kürzel</label>
                        <input id="course-code" name="code" class="mono" required pattern="[A-Z0-9]{2,10}"
                            maxlength="10" autocomplete="off" spellcheck="false" placeholder="CNEJ"
                            aria-describedby="course-code-hint">
                        <small id="course-code-hint">2–10 Großbuchstaben oder Ziffern</small>
                    </div>
                    ${fwpm ? html`
                    <div class="field">
                        <label for="course-capacity">Kapazität</label>
                        <input id="course-capacity" name="capacity" type="number" class="mono" required min="1" step="1"
                            placeholder="30" aria-describedby="course-capacity-hint">
                        <small id="course-capacity-hint">Plätze, mindestens 1</small>
                    </div>` : ""}
                </div>
                <div class="field">
                    <label for="course-title">Titel</label>
                    <input id="course-title" name="title" required autocomplete="off" placeholder="Cloud Native Enterprise Java">
                </div>
                <b-course-message></b-course-message>
                <div class="form-actions">
                    <a class="button ghost" href="/">Abbrechen</a>
                    <button type="submit" class="button primary">${plus}Kurs anlegen</button>
                </div>
            </form>
            ${this.preview()}
        </div>
        `;
    }

    preview() {
        const { code, title, type, capacity } = this.state;
        const places = Number(capacity) > 0 ? Number(capacity) : null;
        return html`
        <aside class="preview" aria-label="Vorschau">
            <p class="eyebrow">Vorschau</p>
            <div class="preview-card">
                <span class="code ${code ? "" : "placeholder"}">${code || "KÜRZEL"}</span>
                <span class="title ${title ? "" : "placeholder"}">${title || "Titel des Kurses"}</span>
                <div class="preview-meta">
                    ${typeTag(type)}
                    ${type === "FWPM"
                        ? html`<span class="figure">0 <span class="of">/ ${places ?? "–"}</span></span>`
                        : html`<span class="unlimited">unbegrenzt</span>`}
                </div>
                ${type === "FWPM" && places ? occupancyMeter({ capacity: places, participantCount: 0 }) : ""}
            </div>
            <p class="preview-note">So erscheint der Kurs in der Kursliste.</p>
        </aside>`;
    }

    /** Keeps the draft in sync; the Kürzel is upper-cased while typing. */
    changed({ target }) {
        if (target.name === "code") {
            const caret = target.selectionStart;
            target.value = target.value.toUpperCase();
            target.setSelectionRange(caret, caret);
        }
        draftChanged(target.name, target.value);
    }

    create(event) {
        event.preventDefault();
        const form = event.target;
        if (form.reportValidity()) {
            createCourse(new FormData(form));
        }
    }
}
customElements.define('b-course-add', Add);
