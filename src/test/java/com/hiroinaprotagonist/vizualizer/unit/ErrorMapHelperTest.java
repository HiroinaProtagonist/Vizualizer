package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.util.ErrorMapHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.graphql.client.ClientGraphQlResponse;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ErrorMapHelperTest {
    private static Map<String, Object> getErrorMap(String type, List<String> path) {
        if (path == null) {
            return Map.of("errors", List.of(Map.of("type", type)));
        } else {
            return Map.of("errors", List.of(
                    Map.of("type", type, "path", path)));
        }
    }

    @Test
    void responseNull() {
        //given
        //when
        //then
        assertThat(ErrorMapHelper.hasErrorType(null, NOT_FOUND, USER_PATH)).isFalse();
    }

    static Stream<Arguments> falseCases() {
        return Stream.of(
                arguments(Map.of("errors", "Error"), NOT_FOUND, USER_PATH),

                arguments(Map.of("errors", List.of()), NOT_FOUND, USER_PATH),
                arguments(Map.of("errors", List.of("Error")), NOT_FOUND, USER_PATH),
                arguments(Map.of("errors", Map.of()), NOT_FOUND, USER_PATH),

                arguments(Map.of("notErrors", Map.of()), NOT_FOUND, USER_PATH),

                arguments(getErrorMap(NOT_FOUND, null), NOT_NOT_FOUND, USER_PATH),
                arguments(getErrorMap(NOT_FOUND, null), NOT_FOUND, USER_PATH),
                arguments(getErrorMap(NOT_NOT_FOUND, null), NOT_FOUND, USER_PATH),

                arguments(getErrorMap(NOT_FOUND, USER_PATH), NOT_FOUND, NOT_USER_PATH),
                arguments(getErrorMap(NOT_FOUND, USER_PATH), NOT_FOUND, List.of("notUser")),
                arguments(getErrorMap(NOT_FOUND, USER_PATH), NOT_FOUND, List.of()),
                arguments(Map.of("errors", List.of(
                                Map.of("type", NOT_NOT_FOUND),
                                Map.of("type", NOT_NOT_FOUND, "path", USER_PATH))),
                        NOT_FOUND, USER_PATH));
    }
    @ParameterizedTest
    @MethodSource("falseCases")
    void testFalseCases(Map<String, Object> errorMap, String type, List<String> path) {
        //given
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);
        when(response.toMap()).thenReturn(errorMap);

        //when
        //then
        assertThat(ErrorMapHelper.hasErrorType(response, type, path)).isFalse();
    }

    static Stream<Arguments> trueCases() {
        return Stream.of(
                arguments(getErrorMap(NOT_FOUND, USER_PATH), NOT_FOUND, USER_PATH),
                arguments(getErrorMap(NOT_FOUND, USER_PATH), NOT_FOUND, null),
                arguments(getErrorMap(NOT_FOUND, null), NOT_FOUND, null),
                arguments(Map.of("errors", List.of(
                        Map.of("type", NOT_NOT_FOUND),
                        Map.of("type", NOT_FOUND, "path", USER_PATH))),
                        NOT_FOUND, USER_PATH));
    }
    @ParameterizedTest
    @MethodSource("trueCases")
    void testTrueCases(Map<String, Object> errorMap, String type, List<String> path) {
        //given
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);
        when(response.toMap()).thenReturn(errorMap);

        //when
        //then
        assertThat(ErrorMapHelper.hasErrorType(response, type, path)).isTrue();
    }
}


