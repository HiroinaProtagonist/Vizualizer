package com.hiroinaprotagonist.vizualizer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.verify;

@SpringBootTest
//@ExtendWith(MockitoExtension.class)
class VizualizerApplicationTests {
	private VizualizerApplication vizualizerApplication;

	@Test
	void contextLoads() {
	}
}
