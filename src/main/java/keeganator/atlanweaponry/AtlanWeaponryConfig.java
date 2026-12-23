package keeganator.atlanweaponry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AtlanWeaponryConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("atlanweaponry");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static AtlanWeaponryConfig instance = new AtlanWeaponryConfig();

    public boolean channelingAimAssist = true;
    public double aimAssistRange = 16.0;
    public double aimAssistStrength = 0.15;

    public static AtlanWeaponryConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("atlanweaponry.json");
        try {
            if (Files.exists(path)) {
                AtlanWeaponryConfig loaded = GSON.fromJson(Files.readString(path), AtlanWeaponryConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }

            instance.aimAssistRange = Math.clamp(instance.aimAssistRange, 1.0, 64.0);
            instance.aimAssistStrength = Math.clamp(instance.aimAssistStrength, 0.0, 1.0);

            Files.writeString(path, instance.toFileText());
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Could not load {}, using defaults", path, e);
        }
    }

    private String toFileText() {
        return """
                {
                  // Should Channeling have passive aim-assist?
                  "channelingAimAssist": %s,

                  // How far a target can be, in blocks (1 to 64)
                  "aimAssistRange": %s,

                  // Turning strength of the trident (0 to 1)
                  "aimAssistStrength": %s
                }
                """.formatted(channelingAimAssist, aimAssistRange, aimAssistStrength);
    }

}
