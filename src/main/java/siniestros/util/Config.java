package siniestros.util;

import io.github.cdimascio.dotenv.Dotenv;

public class Config {
	private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static String get(String key) {
        return dotenv.get(key);
    }

    public static String get(String key, String defaultValue) {
        String val = dotenv.get(key);
        return (val != null && !val.isBlank()) ? val : defaultValue;
    }
}
