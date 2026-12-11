import BElement from "../../BElement.js";
import { html } from "lit-html";
import { check } from "./Icons.js";

/**
 * Confirms a successful action. The status region stays in the document;
 * only its content changes, so assistive technology announces it politely.
 */
class Toast extends BElement {

    extractState({ courses: { notice } }) {
        return { notice };
    }

    view() {
        const { notice } = this.state;
        return html`
        <div role="status" class="toast-region">
            ${notice ? html`<p class="toast">${check}<span>${notice}</span></p>` : ""}
        </div>`;
    }
}
customElements.define('b-course-toast', Toast);
