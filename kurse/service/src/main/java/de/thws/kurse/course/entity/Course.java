package de.thws.kurse.course.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import jakarta.json.Json;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;

/// Ein Kurs mit seinen Teilnehmern. `type` ist `null`, wenn der Typ fehlt oder unbekannt ist;
/// `capacity` ist `null`, wenn keine Kapazität angegeben ist (Hauptfach).
public record Course(String code, String title, CourseType type, Integer capacity, List<Participant> participants) {

    static final Pattern CODE = Pattern.compile("[A-Z0-9]{2,10}");

    public Course {
        participants = participants == null ? List.of() : List.copyOf(participants);
    }

    public static Course fromJSON(JsonObject json) {
        var type = CourseType.parse(Participant.text(json, "type")).orElse(null);
        var capacity = json.get("capacity") instanceof JsonNumber number ? number.intValue() : null;
        return new Course(Participant.text(json, "code"), Participant.text(json, "title"), type, capacity, List.of());
    }

    public List<String> violations() {
        var violations = new ArrayList<String>();
        if (this.code == null || !CODE.matcher(this.code).matches()) {
            violations.add("Das Kürzel muss aus 2 bis 10 Großbuchstaben oder Ziffern bestehen.");
        }
        if (this.title == null || this.title.isBlank()) {
            violations.add("Der Titel fehlt.");
        }
        if (this.type == null) {
            violations.add("Der Typ muss FWPM oder HAUPTFACH sein.");
        } else if (this.type.isLimited() && (this.capacity == null || this.capacity < 1)) {
            violations.add("Ein FWPM braucht eine Kapazität von mindestens 1.");
        } else if (!this.type.isLimited() && this.capacity != null) {
            violations.add("Ein Hauptfach hat keine Kapazität.");
        }
        return List.copyOf(violations);
    }

    public int participantCount() {
        return this.participants.size();
    }

    public boolean isFull() {
        return this.type.isLimited() && this.participantCount() >= this.capacity;
    }

    public boolean isOverbooked() {
        return this.type.isLimited() && this.participantCount() > this.capacity;
    }

    public boolean isEnrolled(String matriculationNumber) {
        return this.participants.stream()
                .anyMatch(participant -> participant.hasMatriculationNumber(matriculationNumber));
    }

    public Course enroll(Participant participant) {
        var enrolled = new ArrayList<>(this.participants);
        enrolled.add(participant);
        return new Course(this.code, this.title, this.type, this.capacity, enrolled);
    }

    public Course withdraw(String matriculationNumber) {
        var remaining = this.participants.stream()
                .filter(participant -> !participant.hasMatriculationNumber(matriculationNumber))
                .toList();
        return new Course(this.code, this.title, this.type, this.capacity, remaining);
    }

    public Course withTitleAndCapacity(String title, Integer capacity) {
        return new Course(this.code, title, this.type, capacity, this.participants);
    }

    public JsonObject toJSON() {
        var builder = Json.createObjectBuilder()
                .add("code", this.code)
                .add("title", this.title)
                .add("type", this.type.name());
        if (this.capacity != null) {
            builder.add("capacity", this.capacity);
        }
        return builder
                .add("participantCount", this.participantCount())
                .build();
    }
}
