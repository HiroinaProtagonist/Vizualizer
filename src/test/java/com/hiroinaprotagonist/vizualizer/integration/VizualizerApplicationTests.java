package com.hiroinaprotagonist.vizualizer.integration;

import com.hiroinaprotagonist.vizualizer.config.GitHubProperties;
import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class VizualizerApplicationTests {

	@Autowired
	private GitHubUsername userProp;

	@Autowired
	private GitHubProperties props;

	@Test
	void contextLoadsConfig() {
		assertEquals(GITHUB_URL, props.url());
		assertEquals(GITHUB_TOKEN, props.token());
		assertEquals(KNOWN_USERNAME, userProp.username());
	}
}
