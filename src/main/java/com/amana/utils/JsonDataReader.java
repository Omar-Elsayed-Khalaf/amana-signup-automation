package com.amana.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class JsonDataReader {

    private static final JsonNode ROOT;

    static {
        try (InputStream in = JsonDataReader.class.getClassLoader()
                .getResourceAsStream("testdata.json")) {
            if (in == null) {
                throw new IllegalStateException("testdata.json not found on classpath");
            }
            ROOT = new ObjectMapper().readTree(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Failed to load testdata.json: " + e.getMessage());
        }
    }

    private JsonDataReader() {
    }

    /** Simple dotted path lookup e.g. get("validUser.firstName") */
    public static String get(String dottedPath) {
        JsonNode node = ROOT;
        for (String key : dottedPath.split("\\.")) {
            node = node.get(key);
            if (node == null) {
                throw new IllegalArgumentException("Missing test data key: " + dottedPath);
            }
        }
        return node.asText();
    }

    public static List<Object[]> getNameBVACases() {
        List<Object[]> result = new ArrayList<>();
        for (JsonNode node : ROOT.get("nameFieldBVA")) {
            JsonNode firstNameErrorNode = node.get("firstNameError");
            JsonNode lastNameErrorNode = node.get("lastNameError");
            result.add(new Object[]{
                    node.get("firstName").asText(),
                    node.get("lastName").asText(),
                    node.get("expectedValid").asBoolean(),
                    node.get("description").asText(),
                    firstNameErrorNode.isNull() ? null : firstNameErrorNode.asText(),
                    lastNameErrorNode.isNull()  ? null : lastNameErrorNode.asText()
            });
        }
        return result;
    }
}