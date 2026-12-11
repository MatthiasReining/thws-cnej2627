package de.thws.kurse.course.control;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import de.thws.kurse.course.entity.Course;
import de.thws.kurse.course.entity.Participant;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@ApplicationScoped
public class Courses {

    Map<String, Course> courses = new ConcurrentHashMap<>();

    public Course save(Course course) {
        var violations = course.violations();
        if (!violations.isEmpty()) {
            throw invalid(violations);
        }
        if (this.courses.putIfAbsent(course.code(), course) != null) {
            throw conflict("Ein Kurs mit dem Kürzel %s existiert bereits.".formatted(course.code()));
        }
        return course;
    }

    public List<Course> all() {
        return this.courses.values().stream()
                .sorted(Comparator.comparing(Course::code))
                .toList();
    }

    public Course find(String code) {
        var course = this.courses.get(code);
        if (course == null) {
            throw notFound(code);
        }
        return course;
    }

    /// Kürzel und Typ in `changes` sind `null`, wenn die Änderung sie nicht angibt.
    public Course update(String code, Course changes) {
        return this.courses.compute(code, (key, current) -> applyChanges(key, current, changes));
    }

    public void delete(String code) {
        if (this.courses.remove(code) == null) {
            throw notFound(code);
        }
    }

    public Participant enroll(String code, Participant participant) {
        this.courses.compute(code, (key, current) -> enroll(key, current, participant));
        return participant;
    }

    public void withdraw(String code, String matriculationNumber) {
        this.courses.compute(code, (key, current) -> withdraw(key, current, matriculationNumber));
    }

    public List<Participant> participants(String code) {
        return this.find(code).participants();
    }

    static Course applyChanges(String code, Course current, Course changes) {
        if (current == null) {
            throw notFound(code);
        }
        var violations = new ArrayList<String>();
        if (changes.code() != null && !changes.code().equals(code)) {
            violations.add("Das Kürzel eines Kurses ist unveränderlich.");
        }
        if (changes.type() != null && changes.type() != current.type()) {
            violations.add("Der Typ eines Kurses ist unveränderlich.");
        }
        var updated = current.withTitleAndCapacity(changes.title(), changes.capacity());
        violations.addAll(updated.violations());
        if (!violations.isEmpty()) {
            throw invalid(violations);
        }
        if (updated.isOverbooked()) {
            throw conflict("Die Kapazität %d ist kleiner als die Teilnehmerzahl %d."
                    .formatted(updated.capacity(), updated.participantCount()));
        }
        return updated;
    }

    static Course enroll(String code, Course current, Participant participant) {
        if (current == null) {
            throw notFound(code);
        }
        var violations = participant.violations();
        if (!violations.isEmpty()) {
            throw invalid(violations);
        }
        if (current.isEnrolled(participant.matriculationNumber())) {
            throw conflict("Der Student %s ist bereits eingeschrieben.".formatted(participant.matriculationNumber()));
        }
        if (current.isFull()) {
            throw conflict("Der Kurs %s hat seine Kapazität von %d erreicht.".formatted(code, current.capacity()));
        }
        return current.enroll(participant);
    }

    static Course withdraw(String code, Course current, String matriculationNumber) {
        if (current == null) {
            throw notFound(code);
        }
        if (!current.isEnrolled(matriculationNumber)) {
            throw new NotFoundException(rejection(Status.NOT_FOUND,
                    "Der Student %s ist im Kurs %s nicht eingeschrieben.".formatted(matriculationNumber, code)));
        }
        return current.withdraw(matriculationNumber);
    }

    static BadRequestException invalid(List<String> violations) {
        return new BadRequestException(rejection(Status.BAD_REQUEST, String.join(" ", violations)));
    }

    static ClientErrorException conflict(String reason) {
        return new ClientErrorException(rejection(Status.CONFLICT, reason));
    }

    static NotFoundException notFound(String code) {
        return new NotFoundException(rejection(Status.NOT_FOUND, "Es gibt keinen Kurs mit dem Kürzel %s.".formatted(code)));
    }

    static Response rejection(Status status, String reason) {
        return Response.status(status)
                .type(MediaType.TEXT_PLAIN_TYPE.withCharset("UTF-8"))
                .entity(reason)
                .build();
    }
}
