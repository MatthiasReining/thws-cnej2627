/**
 * Store configuration. Course data lives in the backend; the store holds
 * only what the current view shows and is not persisted.
 */
import { configureStore } from "@reduxjs/toolkit";
import { courses } from "./course/entity/CoursesReducer.js";

const reducer = {
    courses
}
const store = configureStore({ reducer });
export default store;
