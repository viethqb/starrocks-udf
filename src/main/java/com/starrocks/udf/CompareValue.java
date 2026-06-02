package com.starrocks.udf;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.regex.Pattern;

public class CompareValue {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern BETWEEN_PATTERN = Pattern.compile("^-?[0-9]+(\\.[0-9]+)?,-?[0-9]+(\\.[0-9]+)?$");

    public Boolean evaluate(Double value, String conditionJson) {
        if (value == null || conditionJson == null) {
            return null;
        }

        JsonNode node;
        try {
            node = MAPPER.readTree(conditionJson);
        } catch (Exception e) {
            throw new RuntimeException("Invalid JSON: " + conditionJson, e);
        }

        String combinator = node.path("combinator").asText(null);
        String valuesStr = node.path("values").asText(null);

        if (combinator == null) {
            throw new RuntimeException("Missing 'combinator' field in: " + conditionJson);
        }
        if (valuesStr == null) {
            throw new RuntimeException("Missing 'values' field in: " + conditionJson);
        }

        switch (combinator) {
            case ">":
                return value > Double.parseDouble(valuesStr);
            case "<":
                return value < Double.parseDouble(valuesStr);
            case ">=":
                return value >= Double.parseDouble(valuesStr);
            case "<=":
                return value <= Double.parseDouble(valuesStr);
            case "=":
                return value.doubleValue() == Double.parseDouble(valuesStr);
            case "between":
                if (!BETWEEN_PATTERN.matcher(valuesStr).matches()) {
                    throw new RuntimeException(
                            "Invalid between format: " + valuesStr + " - Expected format: number,number");
                }
                String[] parts = valuesStr.split(",");
                double low = Double.parseDouble(parts[0]);
                double high = Double.parseDouble(parts[1]);
                return value >= low && value <= high;
            default:
                throw new RuntimeException("Invalid combinator: " + combinator);
        }
    }
}
