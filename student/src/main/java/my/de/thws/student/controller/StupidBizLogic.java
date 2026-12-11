package my.de.thws.student.controller;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StupidBizLogic {

    public void doStupidStuff() {
        System.out.println("im stupid method" + 42 / 0);
    }

    public void doStupidStuffSafety() {
        try {
            System.out.println("im stupid method" + 42 / 0);
        } catch (Exception e) {
            throw new ThwsException("stupid things happened ");
        }
    }

}
