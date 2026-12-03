package com.hiroinaprotagonist.vizualizer;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

@NoArgsConstructor
public final class DeserializationHelper {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .findAndAddModules()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    //Record record = ThisClass.load(filepath, Record.class);
    public static <T> T load(String filepath, Class<T> type) {
        try (InputStream input = DeserializationHelper.class.getResourceAsStream(filepath)) {
            if (input == null) {
                throw new IllegalArgumentException("Not found: " + filepath);
            }

            return MAPPER.readValue(input, type);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    //List<Record> list = ThisClass.load(filepath, new TypeReference<>() {});
    public static <T> T load(String filepath, TypeReference<T> type) {
        try (InputStream input = DeserializationHelper.class.getResourceAsStream(filepath)) {
            if (input == null) {
                throw new IllegalArgumentException("Not found: " + filepath);
            }

            return MAPPER.readValue(input, type);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
