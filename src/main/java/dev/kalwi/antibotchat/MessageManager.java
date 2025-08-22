package dev.kalwi.antibotchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MessageManager {
    private final AntiBotChatPlugin plugin;
    private MiniMessage mini;
    private LegacyComponentSerializer legacy;
    private FileConfiguration messages;
    private String prefixRaw;

    public MessageManager(AntiBotChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        this.mini = MiniMessage.miniMessage();
        this.legacy = LegacyComponentSerializer.legacySection(); // § + hex (§x) support
        File f = new File(plugin.getDataFolder(), "messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(f);
        this.prefixRaw = messages.getString("prefix", "<gray>[AntiBot]</gray>");
    }

    /** Render ke Component (kalau nanti butuh di Paper). */
    public Component render(String key, Object... kv) {
        String raw = messages.getString(key, "<red>Missing message: " + key + "</red>");
        Map<String, String> map = new HashMap<>();
        map.put("prefix", prefixRaw);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            String k = String.valueOf(kv[i]);
            String v = String.valueOf(kv[i + 1]);
            map.put(k, v);
        }
        for (Map.Entry<String, String> e : map.entrySet()) {
            raw = raw.replace("<" + e.getKey() + ">", e.getValue());
        }
        return mini.deserialize(raw);
    }

    /** Render ke String legacy (untuk Spigot sendMessage(String)). */
    public String renderLegacy(String key, Object... kv) {
        return legacy.serialize(render(key, kv));
    }
}
