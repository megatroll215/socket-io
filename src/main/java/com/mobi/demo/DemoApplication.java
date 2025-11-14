package com.mobi.demo;

import com.mobi.demo.util.LetterCounter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		System.out.println(LetterCounter.countLettersAsString("Hello World"));
		SpringApplication.run(DemoApplication.class, args);
	}

}
