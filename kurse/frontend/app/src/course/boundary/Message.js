import BElement from "../../BElement.js";
import { html } from "lit-html";
import { alert } from "./Icons.js";

/**
 * Shows the message of the backend. The live region is always present,
 * so screen readers announce a message as soon as it appears.
 */
class Message extends BElement {

    extractState({ courses: { message } }) {
        return { message };
    }

    view() {
        const { message } = this.state;
        return html`<p role="alert" class="message ${message ? "visible" : ""}">${message ? html`${alert}<span>${message}</span>` : ""}</p>`;
    }
}
customElements.define('b-course-message', Message);
