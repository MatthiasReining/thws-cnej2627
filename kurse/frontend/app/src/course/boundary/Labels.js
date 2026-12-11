import { html } from "lit-html";

/*
 * Small presentation helpers shared by the course views.
 */

/**
 * @param {"FWPM"|"HAUPTFACH"} type
 * @returns {string} display name of the course type
 */
export const typeLabel = type => type === "HAUPTFACH" ? "Hauptfach" : type;

/**
 * The course type as colored dot plus name — the color comes from data-type in CSS.
 * @param {"FWPM"|"HAUPTFACH"} type
 */
export const typeTag = type => html`<span class="type-tag" data-type="${type}">${typeLabel(type)}</span>`;

/**
 * Fill level of an FWPM as native <meter>: the browser picks the color from
 * low/high/optimum — free (optimum), almost full (suboptimum), full.
 * @param {{capacity: number, participantCount: number}} course
 */
export const occupancyMeter = ({ capacity, participantCount }) => html`
    <meter min="0" max="${capacity}" value="${participantCount}"
        low="${Math.floor(capacity * 0.75)}" high="${capacity - 0.5}" optimum="0"
        aria-label="Auslastung"></meter>`;

/**
 * @param {number} count
 * @returns {string} "1 Teilnehmer", "2 Teilnehmern" as in "mit 2 Teilnehmern"
 */
export const withParticipants = count =>
    count === 0 ? "ohne Teilnehmer" : `mit ${count} ${count === 1 ? "Teilnehmer" : "Teilnehmern"}`;

/**
 * @param {string} name
 * @returns {string} up to two initials for the avatar
 */
export const initials = name => name.trim().split(/\s+/)
    .map(part => part[0])
    .filter(Boolean)
    .slice(0, 2)
    .join("")
    .toUpperCase();

/**
 * A stable color bucket (0–7) per student, so the same person keeps
 * the same avatar color in every course.
 * @param {string} matriculationNumber
 */
export const hue = matriculationNumber =>
    [...matriculationNumber].reduce((sum, digit) => sum + Number(digit), 0) % 8;
