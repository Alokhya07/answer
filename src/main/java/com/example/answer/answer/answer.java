package com.example.answer.answer;

import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.type.TypeReference;

public class answer {

    static class Root {
        public String base;
        public String value;
    }

    public static void main(String[] args) throws Exception {
        String file1 = "testcase1.json";
        String file2 = "testcase2.json";

        System.out.println("Secret for Testcase 1 = " + recoverSecret(file1));
        System.out.println("Secret for Testcase 2 = " + recoverSecret(file2));
    }

    public static BigInteger recoverSecret(String filename) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        byte[] jsonData;

        // Try to load from classpath (src/main/resources)
        InputStream is = answer.class.getResourceAsStream("/" + filename);
        if (is == null) {
            throw new FileNotFoundException("File " + filename + " not found in resources folder.");
        }
        jsonData = is.readAllBytes();

        Map<String, Object> root = mapper.readValue(jsonData, new TypeReference<Map<String, Object>>() {});

        Map<String, Object> keys = (Map<String, Object>) root.get("keys");
        int k = (int) keys.get("k");

        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : root.keySet()) {
            if (key.equals("keys")) continue;
            Root r = mapper.convertValue(root.get(key), Root.class);
            BigInteger y = decodeValue(r.value, r.base);
            BigInteger x = new BigInteger(key);
            xs.add(x);
            ys.add(y);
        }

        if (xs.size() < k) {
            throw new RuntimeException("Not enough points: have " + xs.size() + ", need " + k);
        }
        return lagrangeAtZero(xs.subList(0, k), ys.subList(0, k));
    }
    public static BigInteger decodeValue(String val, String baseStr) {
        int base = Integer.parseInt(baseStr);
        return new BigInteger(val, base);
    }
    public static BigInteger lagrangeAtZero(List<BigInteger> xs, List<BigInteger> ys) {
        int k = xs.size();
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = xs.get(i);
            BigInteger yi = ys.get(i);

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (j == i) continue;
                BigInteger xj = xs.get(j);
                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
}