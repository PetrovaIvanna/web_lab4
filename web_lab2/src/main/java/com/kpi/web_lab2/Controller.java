package com.kpi.web_lab2;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

	@GetMapping("/hello")
	public String sayHello() {

		String studentName = "Petrova Ivanna";
		String studentGroup = "KP-31";

		return "Hello from " + studentName + " " + studentGroup;
	}
}
