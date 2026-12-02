package utils;

import java.util.UUID;

public final class DataGenerator {

    private DataGenerator() {
    }

    public static String uniqueEmail() {
        String uniqueSuffix = System.currentTimeMillis() + "." + UUID.randomUUID().toString().substring(0, 6);
        return ConfigReader.get("user.email.prefix") + "." + uniqueSuffix + "@" + ConfigReader.get("user.email.domain");
    }
}
