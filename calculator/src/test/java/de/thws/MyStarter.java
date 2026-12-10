package de.thws;

import jakarta.annotation.PostConstruct;

@ThwsStarter
public class MyStarter {

    public MyStarter() {
        System.out.println("MyStarter#constructor initialized");
    }

    @PostConstruct
    public void startup() {
        System.out.println("MyStarter#startup called");
    }
}
