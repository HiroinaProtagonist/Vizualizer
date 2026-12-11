package com.hiroinaprotagonist.vizualizer.util;

import lombok.experimental.UtilityClass;
import org.springframework.graphql.client.ClientGraphQlResponse;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@UtilityClass
public class ErrorMapHelper {
    public static boolean hasErrorType(ClientGraphQlResponse response, String type, List<String> path) {
        return response != null
                && response.toMap().get("errors") instanceof List<?> errors
                && errors.stream().anyMatch(e -> e instanceof Map<?, ?> error
                && type.equals(error.get("type"))
                && (Objects.isNull(path) || path.equals(error.get("path"))));
    }
}
