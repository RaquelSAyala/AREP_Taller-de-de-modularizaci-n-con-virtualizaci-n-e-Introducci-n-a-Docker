package co.edu.escuelaing.sparkdockerdemolive.framework;

import java.util.Map;

public class Request {
    private Map<String, String> queryParams;

    public Request(Map<String, String> queryParams) {
        this.queryParams = queryParams;
    }

    public String getValues(String key) {
        return queryParams.get(key);
    }
}
