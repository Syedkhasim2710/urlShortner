package com.url.api.util;

// This class is now obsolete. Use org.unbroken-dome.base62.Base62 from the external library instead.
import java.math.BigInteger;

public class Base62 {
    private static final BigInteger BASE = BigInteger.valueOf(62);
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String encode(long value) {
        if (value == 0L) {
            return "0";
        }
        BigInteger number = BigInteger.valueOf(value);
        StringBuilder sb = new StringBuilder();
        while (number.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] quotientAndRemainder = number.divideAndRemainder(BASE);
            sb.append(ALPHABET.charAt(quotientAndRemainder[1].intValue()));
            number = quotientAndRemainder[0];
        }
        return sb.reverse().toString();
    }

    public static long decode(String str) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < str.length(); i++) {
            int digit = ALPHABET.indexOf(str.charAt(i));
            if (digit == -1) {
                throw new IllegalArgumentException("Invalid character in Base62 string: " + str.charAt(i));
            }
            result = result.multiply(BASE).add(BigInteger.valueOf(digit));
        }
        return result.longValue();
    }
}

