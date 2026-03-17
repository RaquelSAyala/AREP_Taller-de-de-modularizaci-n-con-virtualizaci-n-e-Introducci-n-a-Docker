package co.edu.escuelaing.sparkdockerdemolive.framework;

public class Response {
    private String contentType = "text/plain";

    public void type(String type) {
        this.contentType = type;
    }

    public String getContentType() {
        return contentType;
    }
}
