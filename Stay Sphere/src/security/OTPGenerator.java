package security;

import java.util.Random;

public class OTPGenerator {
    public static String generate6Digit() {
        return String.valueOf(100000 + new Random().nextInt(900000));
    }
}
