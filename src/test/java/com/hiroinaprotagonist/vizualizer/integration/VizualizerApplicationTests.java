package com.hiroinaprotagonist.vizualizer.integration;

import com.hiroinaprotagonist.vizualizer.TestConstants;
import com.hiroinaprotagonist.vizualizer.config.GitHubProperties;
import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
//@TestPropertySource(properties = {
//		"commits.github.url=" + GITHUB_URL,
//		"commits.github.token=" + GITHUB_TOKEN,
//		"commits.github.username=" + KNOWN_USERNAME})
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
