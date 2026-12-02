package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.HttpSyncGraphQlClientConfig;
import com.hiroinaprotagonist.vizualizer.config.RestClientConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@RestClientTest()
@Import({RestClientConfig.class, HttpSyncGraphQlClientConfig.class})
@ActiveProfiles("test")
public class HttpSyncGraphQlClientConfigTest {

//    @Mock
//    private RestClient restClient;

    @Autowired
    private HttpSyncGraphQlClientConfig graphQlClientConfig;

//    @Autowired
//    private MockRestServiceServer mockServer;

    @Test
    void GraphQLClientHasBasicSetup() {
        //given
        //when

        //then
        assertNotNull(graphQlClientConfig);
    }

}
