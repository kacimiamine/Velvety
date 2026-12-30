package com.kacimiamine.velvety.util;

import com.destroystokyo.paper.VersionHistoryManager;
import com.destroystokyo.paper.util.VersionFetcher;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import io.papermc.paper.ServerBuildInfo;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.TextColor.color;
import static io.papermc.paper.ServerBuildInfo.StringRepresentation.VERSION_SIMPLE;

@DefaultQualifier(NonNull.class)
public class VelvetyVersionFetcher implements VersionFetcher {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private static final ComponentLogger COMPONENT_LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());
    private static final String DOWNLOAD_PAGE = "https://github.com/kacimiamine/Velvety/releases";
    private static final String REPOSITORY = "kacimiamine/Velvety";
    private static final ServerBuildInfo BUILD_INFO = ServerBuildInfo.buildInfo();
    private static final String USER_AGENT = BUILD_INFO.brandName() + "/" + BUILD_INFO.asString(VERSION_SIMPLE) + " (https://github.com/kacimiamine/Velvety)";
    private static final Gson GSON = new Gson();

    enum FetchStatus {
        ERROR,
        UNKNOWN,
        OUTDATED,
        LATEST,
        LATEST_IS_BETA
    }

    record FetchResult(String latest, FetchStatus status) {}

    @Override
    public long getCacheTime() {
        return 720000;
    }

    @Override
    public Component getVersionMessage() {
        final Component updateMessage;
        if (BUILD_INFO.velvetyVersion().isEmpty() && BUILD_INFO.gitCommit().isEmpty()) {
            updateMessage = text("You are running a development version without access to version information", color(0xFF5300));
        } else {
            updateMessage = getUpdateStatusMessage();
        }
        final @Nullable Component history = this.getHistory();

        return history != null ? Component.textOfChildren(updateMessage, Component.newline(), history) : updateMessage;
    }

    public static void getUpdateStatusStartupMessage() {
        FetchResult result = new FetchResult(BUILD_INFO.velvetyVersion(), FetchStatus.ERROR);

        final String velvetyVersion = BUILD_INFO.velvetyVersion();
        if (velvetyVersion.isEmpty() && BUILD_INFO.gitCommit().isEmpty()) {
            COMPONENT_LOGGER.warn(text("*** You are running a development version without access to version information ***"));
        } else {
            if (!velvetyVersion.isEmpty()) {
                result = fetchFromReleases(velvetyVersion);
            } else {
                final Optional<String> gitBranch = BUILD_INFO.gitBranch();
                final Optional<String> gitCommit = BUILD_INFO.gitCommit();
                if (gitBranch.isPresent() && gitCommit.isPresent()) {
                    result = fetchFromGitHub(gitBranch.get(), gitCommit.get());
                }
            }

            switch (result.status) {
                case ERROR -> COMPONENT_LOGGER.error(text("*** Error obtaining version information! Cannot fetch version info ***"));
                case UNKNOWN -> COMPONENT_LOGGER.warn(text("*** You are running an unknown version! Cannot fetch version info ***"));
                case OUTDATED -> {
                    COMPONENT_LOGGER.warn(text("*************************************************************************************"));
                    COMPONENT_LOGGER.warn(text("*** You are running an outdated version of Velvety (" + BUILD_INFO.velvetyVersion() + ")! ***"));
                    COMPONENT_LOGGER.warn(text("*** Latest is: " + result.latest + " ***"));
                    COMPONENT_LOGGER.warn(text("*** Please update to the latest version on " + DOWNLOAD_PAGE + " ***"));
                    COMPONENT_LOGGER.warn(text("*************************************************************************************"));
                }
                case LATEST -> {
                    COMPONENT_LOGGER.info(text("*************************************************************************************"));
                    COMPONENT_LOGGER.info(text("You are running the latest version of Velvety (" + BUILD_INFO.velvetyVersion() + ")"));
                    COMPONENT_LOGGER.info(text("*************************************************************************************"));
                }
                case LATEST_IS_BETA -> {
                    COMPONENT_LOGGER.info(text("*************************************************************************************"));
                    COMPONENT_LOGGER.info(text("You are running the latest version of Velvety (" + BUILD_INFO.velvetyVersion() + ")"));
                    COMPONENT_LOGGER.info(text("However, there is a new pre-release update (" + result.latest + ")"));
                    COMPONENT_LOGGER.info(text("Download at: " + DOWNLOAD_PAGE));
                    COMPONENT_LOGGER.info(text("*************************************************************************************"));
                }
            }
        }
    }

    private static Component getUpdateStatusMessage() {
        FetchResult result = new FetchResult(BUILD_INFO.velvetyVersion(), FetchStatus.ERROR);

        final String velvetyVersion = BUILD_INFO.velvetyVersion();
        if (!velvetyVersion.isEmpty()) {
            result = fetchFromReleases(velvetyVersion);
        } else {
            final Optional<String> gitBranch = BUILD_INFO.gitBranch();
            final Optional<String> gitCommit = BUILD_INFO.gitCommit();
            if (gitBranch.isPresent() && gitCommit.isPresent()) {
                result = fetchFromGitHub(gitBranch.get(), gitCommit.get());
            }
        }

        return switch (result.status) {
            case ERROR -> text("Error obtaining version information", NamedTextColor.YELLOW);
            case UNKNOWN -> text("Unknown version", NamedTextColor.YELLOW);
            case OUTDATED -> text("You are running an outdated version of Velvety!", NamedTextColor.YELLOW)
                .append(Component.newline())
                .append(text("Download the new version (" + result.latest + ") at: ")
                    .append(text(DOWNLOAD_PAGE, NamedTextColor.GOLD)
                        .hoverEvent(text("Click to open", NamedTextColor.WHITE))
                        .clickEvent(ClickEvent.openUrl(DOWNLOAD_PAGE))));
            case LATEST -> text("You are running the latest version", NamedTextColor.GREEN);
            case LATEST_IS_BETA -> text("You are running the latest version", NamedTextColor.GREEN)
                .append(Component.newline())
                .append(text("However, there is a new pre-release update (" + result.latest + ") to download at: ")
                    .append(text(DOWNLOAD_PAGE, NamedTextColor.GOLD)
                        .hoverEvent(text("Click to open", NamedTextColor.WHITE))
                        .clickEvent(ClickEvent.openUrl(DOWNLOAD_PAGE))));
        };
    }

    private static int compareVersions(final String currentVersion, final String versionToCompare) {
        final String[] currentParts = currentVersion.split("\\.");
        final String[] compareParts = versionToCompare.split("\\.");

        for (int i = 0; i < (Math.max(currentParts.length, compareParts.length)); i++) {
            final int a = i < currentParts.length ? Integer.parseInt(currentParts[i]) : 0;
            final int b = i < compareParts.length ? Integer.parseInt(compareParts[i]) : 0;
            if (a == b) continue;
            return Integer.compare(a, b);
        }

        return 0;
    }

    private static FetchResult fetchFromReleases(final String velvetyVersion) {
        try {
            final HttpURLConnection connection = (HttpURLConnection) URI.create("https://api.github.com/repos/%s/releases?per_page=100".formatted(REPOSITORY)).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.connect();
            if (connection.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) return new FetchResult(velvetyVersion, FetchStatus.UNKNOWN); // Unknown release
            try (final BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                final JsonArray arr = GSON.fromJson(reader, JsonArray.class);
                String beta = "";
                for (JsonElement element : arr.asList()) {
                    final JsonObject release = element.getAsJsonObject();
                    final String[] tag = release.get("tag_name").getAsString().split("-");
                    if (tag.length != 3 || compareVersions(velvetyVersion, tag[1]) >= 0) continue;
                    if (!release.get("prerelease").getAsBoolean()) return new FetchResult(tag[1], FetchStatus.OUTDATED);
                    if (beta.isEmpty()) beta = tag[1];
                }
                return beta.isEmpty() ? new FetchResult(velvetyVersion, FetchStatus.LATEST) : new FetchResult(beta, FetchStatus.LATEST_IS_BETA);
            } catch (final JsonSyntaxException | NumberFormatException e) {
                LOGGER.error("Error parsing json from GitHub's API", e);
                return new FetchResult(velvetyVersion, FetchStatus.ERROR);
            }
        } catch (final IOException e) {
            LOGGER.error("Error while parsing version", e);
            return new FetchResult(velvetyVersion, FetchStatus.ERROR);
        }
    }

    private static FetchResult fetchFromGitHub(final String branch, final String hash) {
        try {
            final HttpURLConnection connection = (HttpURLConnection) URI.create("https://api.github.com/repos/%s/compare/%s...%s".formatted(REPOSITORY, branch, hash)).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.connect();
            if (connection.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) return new FetchResult(hash, FetchStatus.UNKNOWN); // Unknown commit
            try (final BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                final JsonObject obj = GSON.fromJson(reader, JsonObject.class);
                final String status = obj.get("status").getAsString();
                return switch (status) {
                    case "identical" -> new FetchResult(hash, FetchStatus.LATEST);
                    case "behind" -> {
                        final String latest = obj.getAsJsonObject("base_commit").get("sha").getAsString().substring(0, 7);
                        yield new FetchResult(latest, FetchStatus.OUTDATED);
                    }
                    default -> new FetchResult(hash, FetchStatus.ERROR);
                };
            } catch (final JsonSyntaxException | NumberFormatException e) {
                LOGGER.error("Error parsing json from GitHub's API", e);
                return new FetchResult(hash, FetchStatus.ERROR);
            }
        } catch (final IOException e) {
            LOGGER.error("Error while parsing version", e);
            return new FetchResult(hash, FetchStatus.ERROR);
        }
    }

    private @Nullable Component getHistory() {
        final VersionHistoryManager.@Nullable VersionData data = VersionHistoryManager.INSTANCE.getVersionData();
        if (data == null) {
            return null;
        }

        final @Nullable String oldVersion = data.getOldVersion();
        if (oldVersion == null) {
            return null;
        }

        return text("Previous version: " + oldVersion, NamedTextColor.GRAY, TextDecoration.ITALIC);
    }
}
