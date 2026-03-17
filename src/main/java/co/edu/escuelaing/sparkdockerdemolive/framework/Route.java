package co.edu.escuelaing.sparkdockerdemolive.framework;

import java.util.function.BiFunction;

@FunctionalInterface
public interface Route extends BiFunction<Request, Response, String> {
}
