package de.thws;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Vector;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.junit.jupiter.api.Test;

public class ReflectionTest {

    @Test
    public void testWithoutContainer() {
        MyStarter controller = new MyStarter();
        controller.startup();
    }

    @Test
    public void testWeBuildAOwnContainer() {

        try {

            long startTime = System.currentTimeMillis();
            List<Class<?>> allClasses = getAllClasses();
            System.out.println("Dauer der Klassensuche: " + (System.currentTimeMillis() - startTime) + " ms");
            System.out.println("Gefundene Klassen: " + allClasses.size());

            for (Class<?> clazz : allClasses) {

                if (clazz.isAnnotationPresent(ThwsStarter.class)) {
                    Class<?> thwsClass = clazz;
                    ;
                    ThwsStarter annotation = clazz.getAnnotation(ThwsStarter.class);
                    System.out.println(
                            "Gefundene Klasse mit @ThwsStarter: " + thwsClass.getName() + ", value: "
                                    + annotation.value());

                    for (Method method : thwsClass.getDeclaredMethods()) {
                        System.out.println("Gefundene Methode: " + method.getName());
                        if (method.isAnnotationPresent(jakarta.annotation.PostConstruct.class)) {
                            System.out.println("Gefundene Methode mit @PostConstruct: " + method.getName());

                            // implement filter /before after
                            method.invoke(thwsClass.getDeclaredConstructor().newInstance());
                        } else {
                            System.out.println(
                                    "Keine Methode mit @PostConstruct gefunden in Klasse: " + thwsClass.getName());
                        }
                    }

                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static List<Class<?>> getAllClasses() throws IOException {
        List<Class<?>> classes = new ArrayList<>();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // 1. Alle Verzeichnisse im Classpath scannen (z. B. eigene kompilierte Klassen)
        Enumeration<URL> roots = classLoader.getResources("");
        while (roots.hasMoreElements()) {
            URL url = roots.nextElement();
            if ("file".equals(url.getProtocol())) {
                String decodedPath = URLDecoder.decode(url.getFile(), StandardCharsets.UTF_8);
                scanDirectory(new File(decodedPath), "", classes, classLoader);
            }
        }

        // 2. Alle JAR-Dateien im Classpath scannen (z. B. eingebundene Bibliotheken)
        String classpath = System.getProperty("java.class.path");
        for (String entry : classpath.split(File.pathSeparator)) {
            File file = new File(entry);
            if (file.isFile() && file.getName().endsWith(".jar")) {
                scanJar(file, classes, classLoader);
            }
        }

        return classes;
    }

    private static void scanDirectory(File dir, String packagePrefix, List<Class<?>> classes, ClassLoader loader) {
        File[] files = dir.listFiles();
        if (files == null)
            return;

        for (File file : files) {
            if (file.isDirectory()) {
                String nextPrefix = packagePrefix.isEmpty() ? file.getName() : packagePrefix + "." + file.getName();
                scanDirectory(file, nextPrefix, classes, loader);
            } else if (file.getName().endsWith(".class") && !file.getName().equals("module-info.class")) {
                String simpleName = file.getName().substring(0, file.getName().length() - 6);
                String fullClassName = packagePrefix.isEmpty() ? simpleName : packagePrefix + "." + simpleName;
                tryLoadClass(fullClassName, classes, loader);
            }
        }
    }

    private static void scanJar(File jarFile, List<Class<?>> classes, ClassLoader loader) throws IOException {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.endsWith(".class")
                        && !name.equals("module-info.class")
                        && !name.startsWith("META-INF/")) {
                    String fullClassName = name.substring(0, name.length() - 6).replace('/', '.');
                    tryLoadClass(fullClassName, classes, loader);
                }
            }
        }
    }

    private static void tryLoadClass(String className, List<Class<?>> classes, ClassLoader loader) {
        try {
            // false = Klasse wird geladen, aber static-Blöcke werden nicht ausgeführt
            classes.add(Class.forName(className, false, loader));
        } catch (Throwable ignored) {
            // Überspringt Klassen, deren optionale Abhängigkeiten im Classpath fehlen
        }
    }
}
