package co.edu.escuelaing.sparkdockerdemolive;

import co.edu.escuelaing.sparkdockerdemolive.framework.annotations.GetMapping;
import co.edu.escuelaing.sparkdockerdemolive.framework.annotations.RequestParam;
import co.edu.escuelaing.sparkdockerdemolive.framework.annotations.RestController;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class GreetingController {

	private static final String template = "Hello %s!";
	private final AtomicLong counter = new AtomicLong();

	@GetMapping("/hello")
	public String greeting(@RequestParam(value = "name", defaultValue = "Docker") String name) {
		return String.format(template, name);
	}
}
