package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.RestClientConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static graphql.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.web.client.RestClient.builder;

@RestClientTest(RestClientConfig.class)
@ActiveProfiles("test")
public class RestClientConfigTest {

    @Autowired
    private RestClient restClient;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    void restClientExistsAsExpected() {
        assertNotNull(restClient);
    }

    @Test
    void restClientSetupBaseurlHeadersAsExpected() {

        mockServer.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + GITHUB_TOKEN))
                .andRespond(withSuccess());

        restClient.get().uri(GITHUB_URL)
                .retrieve()
                .toBodilessEntity();
        mockServer.verify();
    }
}
