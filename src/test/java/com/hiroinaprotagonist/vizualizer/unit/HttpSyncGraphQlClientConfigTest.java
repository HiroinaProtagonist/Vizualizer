package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.HttpSyncGraphQlClientConfig;
import com.hiroinaprotagonist.vizualizer.config.RestClientConfig;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;

import static com.hiroinaprotagonist.vizualizer.TestConstants.GITHUB_TOKEN;
import static com.hiroinaprotagonist.vizualizer.TestConstants.GITHUB_URL;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest
@Import({RestClientConfig.class, HttpSyncGraphQlClientConfig.class})
@ActiveProfiles("test")
class HttpSyncGraphQlClientConfigTest {

    @Autowired
    private HttpSyncGraphQlClient mockClient;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    void GraphQLClientHasBasicSetup() {
        //given
        //when
        mockServer.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION,
                    "Bearer " + GITHUB_TOKEN))
                .andRespond(withSuccess(new ClassPathResource("json/graphQl_okay_check.json"),
                        MediaType.APPLICATION_JSON));

        //then
        mockClient.document("{ ok }").executeSync();
        mockServer.verify();
    }

}
