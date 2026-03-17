package co.edu.escuelaing.sparkdockerdemolive.framework;

import co.edu.escuelaing.sparkdockerdemolive.framework.annotations.*;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebFramework {
    private static WebFramework instance;
    private Map<String, Route> routes = new HashMap<>();
    private String staticFilesLocation = "webroot";
    private int port = 8080;

    private WebFramework() {}

    public static WebFramework getInstance() {
        if (instance == null) {
            instance = new WebFramework();
        }
        return instance;
    }

    public static void run(Class<?> sourceClass, String[] args) {
        getInstance().scanComponents(sourceClass.getPackage().getName());
        getInstance().startServer();
    }

    private void scanComponents(String packageName) {
        System.out.println("Scanning components in package: " + packageName);
        try {
            List<Class<?>> classes = getClasses(packageName);
            System.out.println("Found " + classes.size() + " classes.");
            for (Class<?> clazz : classes) {
                if (clazz.isAnnotationPresent(RestController.class)) {
                    Object controllerInstance = clazz.getDeclaredConstructor().newInstance();
                    for (Method method : clazz.getDeclaredMethods()) {
                        if (method.isAnnotationPresent(GetMapping.class)) {
                            GetMapping mapping = method.getAnnotation(GetMapping.class);
                            String path = mapping.value();
                            System.out.println("Registering route: " + path + " -> " + clazz.getName() + "." + method.getName());
                            
                            get(path, (req, resp) -> {
                                try {
                                    Parameter[] parameters = method.getParameters();
                                    Object[] argsToPass = new Object[parameters.length];
                                    
                                    for (int i = 0; i < parameters.length; i++) {
                                        Parameter param = parameters[i];
                                        if (param.isAnnotationPresent(RequestParam.class)) {
                                            RequestParam reqParam = param.getAnnotation(RequestParam.class);
                                            String paramName = reqParam.value();
                                            String defaultValue = reqParam.defaultValue();
                                            String value = req.getValues(paramName);
                                            
                                            argsToPass[i] = (value != null) ? value : defaultValue;
                                        } else {
                                            argsToPass[i] = null;
                                        }
                                    }
                                    
                                    return (String) method.invoke(controllerInstance, argsToPass);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    return "Error: " + e.getMessage();
                                }
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<Class<?>> getClasses(String packageName) throws ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        String path = packageName.replace('.', '/');
        
        try {
            List<File> dirs = new ArrayList<>();
            URL resource = Thread.currentThread().getContextClassLoader().getResource(path);
            if (resource != null) {
                dirs.add(new File(resource.toURI()));
            } else {
                System.out.println("Resource not found via ClassLoader for " + path + ". Trying absolute target path.");
                File targetDir = new File("target/classes/" + path);
                if (targetDir.exists()) {
                    dirs.add(targetDir);
                }
            }
            
            for (File directory : dirs) {
                if (directory.exists()) {
                    classes.addAll(findClasses(directory, packageName));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return classes;
    }

    private List<Class<?>> findClasses(File directory, String packageName) throws ClassNotFoundException {
        List<Class<?>> classes = new ArrayList<>();
        if (!directory.exists()) {
            return classes;
        }
        File[] files = directory.listFiles();
        for (File file : files) {
            if (file.isDirectory()) {
                assert !file.getName().contains(".");
                classes.addAll(findClasses(file, packageName + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                classes.add(Class.forName(packageName + '.' + file.getName().substring(0, file.getName().length() - 6)));
            }
        }
        return classes;
    }

    public static void get(String path, Route route) {
        getInstance().routes.put(path, route);
    }

    public static void staticfiles(String location) {
        getInstance().staticFilesLocation = location;
    }

    public Map<String, Route> getRoutes() {
        return routes;
    }

    public String getStaticFilesLocation() {
        return staticFilesLocation;
    }

    private void startServer() {
        HttpServer.getInstance().start();
    }
}
