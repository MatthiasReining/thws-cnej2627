package my.de.thws.student.boundary;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import my.de.thws.student.controller.StupidBizLogic;
import my.de.thws.student.entity.Student;
import tools.jackson.databind.ObjectMapper;

@Path("/students")
public class StudentResource {

    @Inject
    StupidBizLogic bizLogic;

    public StudentResource() {
        System.out.println("im StudentResource constructor");
    }

    List<Student> students = new ArrayList<>();

    @PostConstruct
    void init() {
        System.out.println("im StudentResource#postConstruct");
        for (int i = 0; i < 2; i++) {
            students.add(studentGenerator());
        }
    }

    Student studentGenerator() {
        return new Student(new Random().nextLong(), "Max", "Mustermann", "max.mustermann@disney.com", "1231231321",
                true);
    }

    @GET
    public List<Student> getAllStudents() {

        // how to manage the total size of the list???
        // meta

        return students;
    }

    @GET
    @Path("/stupid2")
    public String stupidMethod() {

        bizLogic.doStupidStuffSafety();
        return "alles super";
    }

    @POST
    public void addStudent(@Valid Student student) {
        System.out.println(student);

        student.setId(new Random().nextLong());

        students.add(student);

    }

    @GET
    @Path("/{id}/json")
    @Produces(MediaType.APPLICATION_JSON)
    public String getStudent(@PathParam("id") Long id) {

        Student s = studentGenerator();
        ObjectMapper mapper = new ObjectMapper();
        String studentJson = mapper.writeValueAsString(s);
        System.out.println(studentJson);
        return studentJson;
    }

    @GET
    @Path("/{id}/csv")
    @Produces("text/csv")
    public String getStudentAsCsv(@PathParam("id") Long id) {
        Student s = studentGenerator();
        String studentCsv = s.getId() + "," + s.getFirstName() + "," + s.getLastName() + "," + s.getEmail() + ","
                + s.getMatriculationNumber() + "," + s.getActive();
        return studentCsv;
    }

    @GET
    @Path("/{id}")
    public Response getStudentFlexible(@PathParam("id") Long id,
            @QueryParam("format") @DefaultValue("json") String format,
            @HeaderParam("Accept") @DefaultValue("*/*") String acceptHeader) {

        // json
        if ("csv".equalsIgnoreCase(format) || acceptHeader.contains("text/csv")) {
            // csv
            String studentCsv = getStudentAsCsv(id);
            return Response.ok(studentCsv).type("text/csv").header("Content-Disposition",
                    "attachment; filename=\"student+" + System.currentTimeMillis() + ".csv\"").build();
        }

        return Response.ok(getStudent(id), MediaType.APPLICATION_JSON_TYPE).build();

    }
}
