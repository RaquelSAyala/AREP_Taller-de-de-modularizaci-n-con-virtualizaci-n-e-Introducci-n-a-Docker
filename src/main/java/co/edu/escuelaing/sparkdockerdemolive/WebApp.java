package co.edu.escuelaing.sparkdockerdemolive;

import static co.edu.escuelaing.sparkdockerdemolive.framework.WebFramework.*;

public class WebApp {
    public static void main(String[] args) {
        staticfiles("webroot");

        get("/hello", (req, resp) -> "Hello " + req.getValues("name"));

        get("/pi", (req, resp) -> {
            return String.valueOf(Math.PI);
        });

        get("/slow-hello", (req, resp) -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "Slow Hello " + req.getValues("name");
        });

        get("/info", (req, resp) -> {
            resp.type("application/json");
            return "{\"status\": \"running\", \"framework\": \"Antigravity-Web\"}";
        });
    }
}
