package de.thws.kurse.course.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;

public record Participant(String matriculationNumber, String name) {

    static final Pattern MATRICULATION_NUMBER = Pattern.compile("\\d{7}");

    public static Participant fromJSON(JsonObject json) {
        return new Participant(text(json, "matriculationNumber"), text(json, "name"));
    }

    public List<String> violations() {
        var violations = new ArrayList<String>();
        if (this.matriculationNumber == null || !MATRICULATION_NUMBER.matcher(this.matriculationNumber).matches()) {
            violations.add("Die Matrikelnummer muss aus genau 7 Ziffern bestehen.");
        }
        if (this.name == null || this.name.isBlank()) {
            violations.add("Der Name fehlt.");
        }
        return List.copyOf(violations);
    }

    public boolean hasMatriculationNumber(String matriculationNumber) {
        return this.matriculationNumber.equals(matriculationNumber);
    }

    public JsonObject toJSON() {
        return Json.createObjectBuilder()
                .add("matriculationNumber", this.matriculationNumber)
                .add("name", this.name)
                .build();
    }

    static String text(JsonObject json, String key) {
        return json.get(key) instanceof JsonString string ? string.getString() : null;
    }
}
