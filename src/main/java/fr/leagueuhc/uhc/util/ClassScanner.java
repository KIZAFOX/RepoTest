package fr.kiza.leagueuhc.util;

import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;

public class ClassScanner {

    /**
     * Find all classes in a package
     */
    public static List<Class<?>> findClasses(String packageName) {
        List<Class<?>> classes = new ArrayList<>();

        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            String path = packageName.replace('.', '/');
            Enumeration<URL> resources = classLoader.getResources(path);

            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();

                if ("file".equals(protocol)) {
                    classes.addAll(findClassesInDirectory(new File(URLDecoder.decode(resource.getPath(), "UTF-8")), packageName));
                } else if ("jar".equals(protocol)) {
                    classes.addAll(findClassesInJar(resource, packageName));
                }
            }
        } catch (Exception e) {
            Bukkit.getLogger().log(Level.SEVERE, "Error scanning classes in package: " + packageName, e);
        }

        return classes;
    }

    /**
     * Find classes in a directory
     */
    private static List<Class<?>> findClassesInDirectory(File directory, String packageName) {
        List<Class<?>> classes = new ArrayList<>();

        if (!directory.exists()) {
            return classes;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return classes;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                classes.addAll(findClassesInDirectory(file, packageName + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + '.' + file.getName().substring(0, file.getName().length() - 6);
                try {
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException e) {
                    Bukkit.getLogger().log(Level.WARNING, "Class not found: " + className, e);
                }
            }
        }

        return classes;
    }

    /**
     * Find classes in a JAR file
     */
    private static List<Class<?>> findClassesInJar(URL jarUrl, String packageName) {
        List<Class<?>> classes = new ArrayList<>();

        try {
            JarURLConnection connection = (JarURLConnection) jarUrl.openConnection();
            JarFile jarFile = connection.getJarFile();
            Enumeration<JarEntry> entries = jarFile.entries();

            String packagePath = packageName.replace('.', '/');

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                if (entryName.startsWith(packagePath) && entryName.endsWith(".class") && !entry.isDirectory()) {
                    String className = entryName.replace('/', '.').substring(0, entryName.length() - 6);
                    try {
                        classes.add(Class.forName(className));
                    } catch (ClassNotFoundException e) {
                        Bukkit.getLogger().log(Level.WARNING, "Class not found: " + className, e);
                    }
                }
            }

            jarFile.close();
        } catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, "Error reading JAR file", e);
        }

        return classes;
    }

    /**
     * Check if a class has a specific annotation
     */
    public static boolean hasAnnotation(Class<?> clazz, Class<?> annotationClass) {
        return clazz.isAnnotationPresent((Class) annotationClass);
    }

    /**
     * Find classes with a specific annotation
     */
    public static List<Class<?>> findClassesWithAnnotation(String packageName, Class<?> annotationClass) {
        List<Class<?>> classes = new ArrayList<>();
        List<Class<?>> allClasses = findClasses(packageName);

        for (Class<?> clazz : allClasses) {
            if (hasAnnotation(clazz, annotationClass)) {
                classes.add(clazz);
            }
        }

        return classes;
    }

    /**
     * Find classes that implement a specific interface
     */
    public static List<Class<?>> findClassesImplementing(String packageName, Class<?> interfaceClass) {
        List<Class<?>> classes = new ArrayList<>();
        List<Class<?>> allClasses = findClasses(packageName);

        for (Class<?> clazz : allClasses) {
            if (interfaceClass.isAssignableFrom(clazz) && !clazz.equals(interfaceClass)) {
                classes.add(clazz);
            }
        }

        return classes;
    }

    /**
     * Find classes that extend a specific class
     */
    public static List<Class<?>> findClassesExtending(String packageName, Class<?> superClass) {
        List<Class<?>> classes = new ArrayList<>();
        List<Class<?>> allClasses = findClasses(packageName);

        for (Class<?> clazz : allClasses) {
            if (superClass.isAssignableFrom(clazz) && !clazz.equals(superClass)) {
                classes.add(clazz);
            }
        }

        return classes;
    }
}