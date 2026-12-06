package beng.kung.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.AuthenticationException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerSession {
    public static final Logger LOGGER = LoggerFactory.getLogger(ServerSession.class);

    public static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Kung-Network");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile String token;
    private static volatile Instant sessionEnd;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String BASE_URL = "https://kung.bengcoding.org";

    public static void signIn() {
        // get challenge
        String challenge = requestChallenge();
        if (challenge.isEmpty()) {
            return;
        }

        // join server
        User user = Minecraft.getInstance().getUser();
        try {
            Minecraft.getInstance()
                    .services()
                    .sessionService()
                    .joinServer(user.getProfileId(), user.getAccessToken(), challenge);
        } catch (AuthenticationException e) {
            LOGGER.error("Exception when trying to sign in to KungServer", e);
            return;
        }
        String name = user.getName();

        // login
        login(name, challenge);
    }

    public static String getToken() {
        if (sessionEnd == null || token == null) {
            signIn();
        } else if (Duration.between(Instant.now(), sessionEnd.minus(Duration.ofMinutes(5)))
                        .getSeconds()
                <= 0) {
            signIn();
        }
        return token;
    }

    private static String requestChallenge() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth/challenge"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException(response.statusCode() + "");
            }
            String challenge = JsonParser.parseString(response.body())
                    .getAsJsonObject()
                    .get("challenge")
                    .getAsString();
            return challenge;
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            LOGGER.error("InterruptedException when trying to request authentication challenge", ie);
        } catch (Exception e) {
            LOGGER.error("Exception when trying to request authentication challenge: ", e);
        }
        return "";
    }

    private static void login(String name, String challenge) {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("challenge", challenge);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            switch (response.statusCode()) {
                case 200:
                    // gut
                    LOGGER.info("Successful login to KungServer");
                    break;
                case 401:
                    // mojang didnt confirm
                    LOGGER.error("Mojang didnt confirm login");
                    return;
                case 429:
                    // too many requests
                    LOGGER.error("Too many requests currently");
                    return;
                default:
                    LOGGER.error("Response with status code: " + response.statusCode());
                    return;
            }
            JsonObject responseBody = JsonParser.parseString(response.body()).getAsJsonObject();
            token = responseBody.get("token").getAsString();
            sessionEnd = Instant.ofEpochMilli(responseBody.get("expiresAt").getAsLong());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("InterruptedException when trying to log in to KungServer", e);
            return;
        } catch (Exception e) {
            LOGGER.error("Exception when trying to log in to KungServer", e);
            return;
        }
    }

    public static String get(String path) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + getToken())
                .POST(HttpRequest.BodyPublishers.noBody())
                .timeout(Duration.ofSeconds(10))
                .build();
        if (getToken() == null) {
            return null;
        }
        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            switch (response.statusCode()) {
                case 200:
                    return response.body();
                case 401:
                    token = null;
                    return get(path);
                default:
                    LOGGER.error("HttpResponse status code " + response.statusCode()
                            + " when reading KungServer respone to \"" + path + "\"");
            }
        } catch (Exception e) {
            LOGGER.error("Exception when reading KungServer respone to \"" + path + "\"");
        }
        return null;
    }
}
