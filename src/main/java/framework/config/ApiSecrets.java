package framework.config;

import framework.constants.FrameworkConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Resolves API credentials without hard-coding secrets in source.
 * <p>
 * Priority (first match wins):
 * <ol>
 *   <li>{@code API_KEY} environment variable (CI, pipelines)</li>
 *   <li>{@code secrets.local.properties} on classpath (local, gitignored)</li>
 *   <li>User config file {@code ~/.restful-api/secrets.properties}</li>
 *   <li>{@code -Dapi.key=} JVM property (local override only)</li>
 * </ol>
 */
public final class ApiSecrets {

    private static final Logger LOG = LoggerFactory.getLogger(ApiSecrets.class);
    private static final String LOCAL_SECRETS_FILE = "secrets.local.properties";
    private static final String USER_SECRETS_PATH = ".restful-api/secrets.properties";
    private static final String API_KEY_PROPERTY = "api.key";

    private ApiSecrets() {
    }

    public static Optional<String> apiKey() {
        return firstPresent(
                fromEnvironment(),
                fromClasspathSecrets(),
                fromUserHomeSecrets(),
                fromSystemProperty());
    }

    private static Optional<String> fromEnvironment() {
        return optionalTrimmed(System.getenv(FrameworkConstants.API_KEY_ENV_VARIABLE));
    }

    private static Optional<String> fromSystemProperty() {
        return optionalTrimmed(System.getProperty(API_KEY_PROPERTY));
    }

    private static Optional<String> fromClasspathSecrets() {
        return readPropertyFile(LOCAL_SECRETS_FILE);
    }

    private static Optional<String> fromUserHomeSecrets() {
        Path userFile = Path.of(System.getProperty("user.home"), USER_SECRETS_PATH);
        if (!Files.isRegularFile(userFile)) {
            return Optional.empty();
        }
        Properties properties = new Properties();
        try (InputStream stream = Files.newInputStream(userFile)) {
            properties.load(stream);
            return optionalTrimmed(properties.getProperty(API_KEY_PROPERTY));
        } catch (IOException exception) {
            LOG.warn("Could not read user secrets file: {}", userFile);
            return Optional.empty();
        }
    }

    private static Optional<String> readPropertyFile(String classpathName) {
        try (InputStream stream = ApiSecrets.class.getClassLoader().getResourceAsStream(classpathName)) {
            if (stream == null) {
                return Optional.empty();
            }
            Properties properties = new Properties();
            properties.load(stream);
            return optionalTrimmed(properties.getProperty(API_KEY_PROPERTY));
        } catch (IOException exception) {
            LOG.warn("Could not read {}", classpathName);
            return Optional.empty();
        }
    }

    @SafeVarargs
    private static Optional<String> firstPresent(Optional<String>... candidates) {
        for (Optional<String> candidate : candidates) {
            if (candidate.isPresent()) {
                return candidate;
            }
        }
        return Optional.empty();
    }

    private static Optional<String> optionalTrimmed(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(value.trim());
    }
}
