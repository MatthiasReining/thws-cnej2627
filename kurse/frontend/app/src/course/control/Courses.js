import { createAction } from "@reduxjs/toolkit";
import store from "../../store.js";
import { apiBase } from "../../app.config.js";

const UNREACHABLE = "Das Backend ist nicht erreichbar.";
const NOTICE_DURATION = 3500;

export const coursesRequestedAction = createAction("coursesRequestedAction");
export const coursesLoadedAction = createAction("coursesLoadedAction");
export const courseRequestedAction = createAction("courseRequestedAction");
export const courseLoadedAction = createAction("courseLoadedAction");
export const filterChangedAction = createAction("filterChangedAction");
export const draftResetAction = createAction("draftResetAction");
export const draftChangedAction = createAction("draftChangedAction");
export const messageAction = createAction("messageAction");
export const noticeAction = createAction("noticeAction");

/**
 * Calls the backend. A rejection (4xx/5xx) or a network failure becomes the
 * shown message; the returned promise then resolves to null.
 * @param {string} path - path below the backend address, e.g. "/courses"
 * @param {RequestInit} [init]
 * @returns {Promise<Response|null>}
 */
const call = async (path, init = {}) => {
    try {
        const response = await fetch(`${apiBase}${path}`, {
            ...init,
            headers: { "Content-Type": "application/json", "Accept": "application/json" }
        });
        if (response.ok) {
            return response;
        }
        const reason = await response.text();
        showMessage(reason || `Das Backend lehnt die Anfrage ab (${response.status}).`);
    } catch (error) {
        console.error(error);
        showMessage(UNREACHABLE);
    }
    return null;
}

/** @param {string} code */
const coursePath = code => `/courses/${encodeURIComponent(code)}`;

/** @param {string} message */
export const showMessage = message => {
    store.dispatch(messageAction(message));
}

let noticeTimer;

/**
 * Confirms a successful action for a few seconds.
 * @param {string} notice
 */
export const notify = notice => {
    clearTimeout(noticeTimer);
    store.dispatch(noticeAction(notice));
    noticeTimer = setTimeout(() => store.dispatch(noticeAction("")), NOTICE_DURATION);
}

export const loadCourses = async _ => {
    store.dispatch(coursesRequestedAction());
    const response = await call("/courses");
    if (response) {
        store.dispatch(coursesLoadedAction(await response.json()));
    }
}

/** @param {"ALLE"|"FWPM"|"HAUPTFACH"} type */
export const filterCourses = type => {
    store.dispatch(filterChangedAction(type));
}

export const resetDraft = _ => {
    store.dispatch(draftResetAction());
}

/**
 * @param {string} name - code, title, type or capacity
 * @param {string} value
 */
export const draftChanged = (name, value) => {
    store.dispatch(draftChangedAction({ name, value }));
}

/** @param {string} code */
export const loadCourse = async code => {
    store.dispatch(courseRequestedAction());
    await reloadCourse(code);
}

/**
 * Loads course and participants without clearing the shown message,
 * so a rejection stays visible after the reload.
 * @param {string} code
 */
const reloadCourse = async code => {
    const courseResponse = await call(coursePath(code));
    if (!courseResponse) {
        return;
    }
    const participantsResponse = await call(`${coursePath(code)}/participants`);
    if (!participantsResponse) {
        return;
    }
    const course = await courseResponse.json();
    const { participants } = await participantsResponse.json();
    store.dispatch(courseLoadedAction({ course, participants }));
}

/**
 * Reads the create form. A main subject carries no capacity.
 * @param {FormData} form
 */
export const createCourse = async form => {
    const course = {
        code: form.get("code"),
        title: form.get("title"),
        type: form.get("type")
    };
    if (course.type === "FWPM") {
        course.capacity = Number(form.get("capacity"));
    }
    showMessage("");
    const response = await call("/courses", { method: "POST", body: JSON.stringify(course) });
    if (response) {
        notify(`Kurs ${course.code} angelegt`);
        navigation.navigate(coursePath(course.code));
    }
}

/**
 * @param {string} code
 * @param {FormData} form - title and, for an FWPM, capacity
 */
export const updateCourse = async (code, form) => {
    const changes = { title: form.get("title") };
    if (form.has("capacity")) {
        changes.capacity = Number(form.get("capacity"));
    }
    showMessage("");
    const response = await call(coursePath(code), { method: "PUT", body: JSON.stringify(changes) });
    if (response) {
        notify("Änderungen gespeichert");
        await reloadCourse(code);
    }
}

/** @param {string} code */
export const deleteCourse = async code => {
    showMessage("");
    const response = await call(coursePath(code), { method: "DELETE" });
    if (response) {
        notify(`Kurs ${code} gelöscht`);
        navigation.navigate("/");
    }
}

/**
 * @param {string} code
 * @param {FormData} form - matriculationNumber and name
 * @returns {Promise<boolean>} true when the backend enrolled the student
 */
export const enrollStudent = async (code, form) => {
    const participant = {
        matriculationNumber: form.get("matriculationNumber"),
        name: form.get("name")
    };
    showMessage("");
    const response = await call(`${coursePath(code)}/participants`, { method: "POST", body: JSON.stringify(participant) });
    if (response) {
        notify(`${participant.name} eingeschrieben`);
        await reloadCourse(code);
    }
    return response !== null;
}

/**
 * @param {string} code
 * @param {import("../entity/CoursesReducer.js").Participant} participant
 */
export const withdrawStudent = async (code, { matriculationNumber, name }) => {
    showMessage("");
    const response = await call(`${coursePath(code)}/participants/${encodeURIComponent(matriculationNumber)}`, { method: "DELETE" });
    if (response) {
        notify(`${name} ausgetragen`);
        await reloadCourse(code);
    }
}
