package com.starrocks.udf;

public class CompareValueTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        CompareValue udf = new CompareValue();

        check("gt true",  true,  udf.evaluate(15.0, "{\"combinator\": \">\", \"values\": \"10.0\"}"));
        check("gt false", false, udf.evaluate(5.0,  "{\"combinator\": \">\", \"values\": \"10.0\"}"));
        check("lt true",  true,  udf.evaluate(5.0,  "{\"combinator\": \"<\", \"values\": \"10.0\"}"));
        check("lt false", false, udf.evaluate(15.0, "{\"combinator\": \"<\", \"values\": \"10.0\"}"));
        check("gte eq",   true,  udf.evaluate(10.0, "{\"combinator\": \">=\", \"values\": \"10.0\"}"));
        check("lte eq",   true,  udf.evaluate(10.0, "{\"combinator\": \"<=\", \"values\": \"10.0\"}"));
        check("eq true",  true,  udf.evaluate(10.0, "{\"combinator\": \"=\", \"values\": \"10.0\"}"));
        check("eq false", false, udf.evaluate(10.5, "{\"combinator\": \"=\", \"values\": \"10.0\"}"));

        check("between in",       true,  udf.evaluate(5.0,  "{\"combinator\": \"between\", \"values\": \"1.0,10.0\"}"));
        check("between low edge", true,  udf.evaluate(1.0,  "{\"combinator\": \"between\", \"values\": \"1.0,10.0\"}"));
        check("between high edge",true,  udf.evaluate(10.0, "{\"combinator\": \"between\", \"values\": \"1.0,10.0\"}"));
        check("between out",      false, udf.evaluate(11.0, "{\"combinator\": \"between\", \"values\": \"1.0,10.0\"}"));
        check("between negative", true,  udf.evaluate(-5.0, "{\"combinator\": \"between\", \"values\": \"-10.0,0.0\"}"));

        check("null value",  null, udf.evaluate(null, "{\"combinator\": \">\", \"values\": \"10.0\"}"));
        check("null cond",   null, udf.evaluate(5.0,  null));

        checkThrows("invalid combinator", udf, 5.0, "{\"combinator\": \"!=\", \"values\": \"10.0\"}");
        checkThrows("invalid between",    udf, 5.0, "{\"combinator\": \"between\", \"values\": \"1.0;10.0\"}");
        checkThrows("invalid json",       udf, 5.0, "not json");

        System.out.println();
        System.out.println("Passed: " + passed + " | Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, Boolean expected, Boolean actual) {
        boolean ok = (expected == null && actual == null)
                || (expected != null && expected.equals(actual));
        if (ok) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void checkThrows(String name, CompareValue udf, Double value, String json) {
        try {
            udf.evaluate(value, json);
            failed++;
            System.out.println("FAIL: " + name + " (expected to throw)");
        } catch (RuntimeException e) {
            passed++;
            System.out.println("PASS: " + name + " -> " + e.getMessage());
        }
    }
}
