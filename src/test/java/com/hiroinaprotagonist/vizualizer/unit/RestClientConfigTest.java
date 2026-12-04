package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.RestClientConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_TOKEN;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_URL;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(RestClientConfig.class)
@ActiveProfiles("test")
public class RestClientConfigTest {

    @Autowired
    private RestClient restClient;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    void restClient_setupBaseurlHeaders_asExpected() {

        mockServer.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + GITHUB_TOKEN))
                .andRespond(withSuccess());

        restClient.get().uri("")
                .retrieve()
                .toBodilessEntity();
        mockServer.verify();
    }
}
