package com.kacimiamine.velvety.config;

import org.bukkit.configuration.file.YamlConfiguration;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.Locale;

@SuppressWarnings("unused")
public abstract class ConfigPart {

    static void load(Object part, String prefix, YamlConfiguration config, YamlConfiguration fallback, int fromVersion) {
        if (part instanceof ConfigPart configPart) configPart.migrate(config, prefix, fromVersion);
        for (Field field : part.getClass().getDeclaredFields()) {
            if (field.isSynthetic() || (field.getModifiers() & (Modifier.PRIVATE | Modifier.STATIC)) != 0) continue;

            String path = prefix + field.getName().replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(Locale.ROOT);
            try {
                field.setAccessible(true);
                Object value = field.get(part);

                if (value instanceof ConfigPart child) {
                    load(child, path + ".", config, fallback, fromVersion);
                    continue;
                }

                if (fallback == null && !config.isSet(path)) config.set(path, toYaml(value));

                Object loaded = config.isSet(path) || fallback == null ? config.get(path) : fallback.get(path);
                field.set(part, fromYaml(loaded, field.getGenericType()));
            } catch (IllegalAccessException | IllegalArgumentException e) {
                throw new RuntimeException("Invalid config value at " + path, e);
            }
        }
    }

    protected void migrate(YamlConfiguration config, String prefix, int fromVersion) {}

    protected static void move(YamlConfiguration config, String from, String to) {
        if (!config.isSet(from)) return;
        config.set(to, config.get(from));
        config.set(from, null);
    }

    static void loadRoot(ConfigPart root, YamlConfiguration config, YamlConfiguration fallback) {
        int fromVersion = config.getInt("config-version", VelvetyConfig.VERSION);
        config.set("config-version", VelvetyConfig.VERSION);
        load(root, "", config, fallback, fromVersion);
    }

    private static Object toYaml(Object value) {
        if (value instanceof Enum<?> e) return e.name().toLowerCase(Locale.ROOT);
        return value;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object fromYaml(Object value, Type type) {
        if (value == null) return null;
        Class<?> raw = (Class<?>) type;

        if (raw.isEnum()) return Enum.valueOf((Class) raw, value.toString().toUpperCase(Locale.ROOT));

        if (value instanceof Number n) {
            if (raw == float.class || raw == Float.class) return n.floatValue();
            if (raw == double.class || raw == Double.class) return n.doubleValue();
            if (raw == long.class || raw == Long.class) return n.longValue();
        }

        if (!raw.isPrimitive() && !raw.isInstance(value)) {
            throw new IllegalArgumentException("Expected " + raw.getSimpleName() + ", got " + value);
        }
        return value;
    }
}
