import { createReducer } from "@reduxjs/toolkit";
import {
    coursesRequestedAction, coursesLoadedAction, courseLoadedAction, courseRequestedAction,
    filterChangedAction, draftResetAction, draftChangedAction, messageAction, noticeAction
} from "../control/Courses.js";

/**
 * @typedef {Object} Course
 * @property {string} code
 * @property {string} title
 * @property {"FWPM"|"HAUPTFACH"} type
 * @property {number} [capacity] - only for FWPM
 * @property {number} participantCount
 */

/**
 * @typedef {Object} Participant
 * @property {string} matriculationNumber
 * @property {string} name
 */

/**
 * @typedef {Object} Draft - the create form as typed so far, for the live preview
 * @property {string} code
 * @property {string} title
 * @property {"FWPM"|"HAUPTFACH"} type
 * @property {string} capacity
 */

/**
 * @typedef {Object} CoursesState
 * @property {Course[]} list - the course list as the backend returned it
 * @property {boolean} loading - true while the course list loads
 * @property {"ALLE"|"FWPM"|"HAUPTFACH"} filter - the type filter of the course list
 * @property {Course|null} course - the course of the detail view
 * @property {Participant[]} participants - the participants of the detail view
 * @property {Draft} draft - the temporal cache of the create form
 * @property {string} message - the message of the backend, or an empty string
 * @property {string} notice - the confirmation of the last successful action, or an empty string
 */

const emptyDraft = { code: "", title: "", type: "FWPM", capacity: "" };

/** @type {CoursesState} */
const initialState = {
    list: [],
    loading: false,
    filter: "ALLE",
    course: null,
    participants: [],
    draft: emptyDraft,
    message: "",
    notice: ""
}

/**
 * @param {CoursesState} state
 * @returns {Course[]} the courses the type filter lets through
 */
export const visibleCourses = ({ list, filter }) =>
    filter === "ALLE" ? list : list.filter(({ type }) => type === filter);

/**
 * @param {Course[]} list
 * @returns {{courses: number, fwpm: number, mainSubjects: number, enrollments: number}}
 */
export const statistics = list => ({
    courses: list.length,
    fwpm: list.filter(({ type }) => type === "FWPM").length,
    mainSubjects: list.filter(({ type }) => type === "HAUPTFACH").length,
    enrollments: list.reduce((sum, { participantCount }) => sum + participantCount, 0)
});

/**
 * @param {Course} course
 * @returns {number|null} free places of an FWPM, null for a main subject
 */
export const freePlaces = ({ type, capacity, participantCount }) =>
    type === "FWPM" ? Math.max(capacity - participantCount, 0) : null;

export const courses = createReducer(initialState, (builder) => {
    builder.addCase(coursesRequestedAction, (state) => {
        state.loading = true;
        state.message = "";
    }).addCase(coursesLoadedAction, (state, { payload }) => {
        state.list = payload;
        state.loading = false;
    }).addCase(filterChangedAction, (state, { payload }) => {
        state.filter = payload;
    }).addCase(courseRequestedAction, (state) => {
        state.course = null;
        state.participants = [];
        state.message = "";
    }).addCase(courseLoadedAction, (state, { payload: { course, participants } }) => {
        state.course = course;
        state.participants = participants;
    }).addCase(draftResetAction, (state) => {
        state.draft = emptyDraft;
        state.message = "";
    }).addCase(draftChangedAction, (state, { payload: { name, value } }) => {
        state.draft[name] = value;
    }).addCase(messageAction, (state, { payload }) => {
        state.message = payload;
        state.loading = false;
    }).addCase(noticeAction, (state, { payload }) => {
        state.notice = payload;
    });
});
