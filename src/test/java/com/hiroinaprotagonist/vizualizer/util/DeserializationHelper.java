package com.hiroinaprotagonist.vizualizer.util;

import lombok.experimental.UtilityClass;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.function.Function;

@UtilityClass
public class DeserializationHelper {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .findAndAddModules()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    //Record record = ThisClass.load(filepath, jsonPointer, Record.class);
    public static <T> T load(String filepath, String jsonPointer, Class<T> type) {
        try (InputStream input = DeserializationHelper.class.getResourceAsStream(filepath)) {
            if (input == null) {
                throw new IllegalArgumentException("Not found: " + filepath);
            }

            JsonNode node = MAPPER.readTree(input).at(jsonPointer);

            if(node.isMissingNode()) {
                throw new IllegalArgumentException(
                        "No node at " + jsonPointer + " in " + filepath);
            }

            return MAPPER.treeToValue(node, type);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    //List<Record> list = ThisClass.load(filepath, jsonPointer, new TypeReference<>() {});
    public static <T> T load(String filepath, String jsonPointer, TypeReference<T> type) {
        try (InputStream input = DeserializationHelper.class.getResourceAsStream(filepath)) {
            if (input == null) {
                throw new IllegalArgumentException("Not found: " + filepath);
            }

            JsonNode node = MAPPER.readTree(input).at(jsonPointer);

            if(node.isMissingNode()) {
                throw new IllegalArgumentException(
                        "No node at " + jsonPointer + " in " + filepath);
            }

            return MAPPER.treeToValue(node, type);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <T> T doMapping(String filepath, String jsonPointer, JavaType type) {
        try (InputStream input = DeserializationHelper.class.getResourceAsStream(filepath)) {
            if (input == null) {
                throw new IllegalArgumentException("Not found: " + filepath);
            }

            JsonNode node = MAPPER.readTree(input).at(jsonPointer);

            if(node.isMissingNode()) {
                throw new IllegalArgumentException(
                        "No node at " + jsonPointer + " in " + filepath);
            }

            return MAPPER.treeToValue(node, type);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static <T> T processJsonFile(String filepath, Class<T> type ) throws IOException {
        //jackson
        try (InputStream input = new ClassPathResource(filepath).getInputStream()) {
            return MAPPER.readValue(input, type);
        }
    }
}
