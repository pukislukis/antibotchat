package dev.kalwi.antibotchat;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class AntiBotChatPlugin extends JavaPlugin {

    private static AntiBotChatPlugin instance;
    private MessageManager messageManager;
    private long firstJoinWaitMillis;
    private boolean requireMoveOnJoin;
    private boolean notifyOnMoveUnlock;
    private String bypassPermission;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveResource("messages.yml", false);

        reloadLocal();

        this.messageManager = new MessageManager(this);
        this.messageManager.reload(); // load messages.yml

        getServer().getPluginManager().registerEvents(new ChatGuardListener(this), this);

        getLogger().info("AntiBotChat enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("AntiBotChat disabled.");
    }

    public void reloadLocal() {
        reloadConfig();
        FileConfiguration cfg = getConfig();
        long minutes = cfg.getLong("first-join-wait-minutes", 5L);
        this.firstJoinWaitMillis = Math.max(0L, minutes) * 60_000L;
        this.requireMoveOnJoin = cfg.getBoolean("require-move-on-join", true);
        this.notifyOnMoveUnlock = cfg.getBoolean("notify-on-move-unlock", true);
        this.bypassPermission = cfg.getString("bypass-permission", "antibot.bypass");
    }

    public MessageManager messages() {
        return messageManager;
    }

    public long getFirstJoinWaitMillis() {
        return firstJoinWaitMillis;
    }

    public boolean isRequireMoveOnJoin() {
        return requireMoveOnJoin;
    }

    public boolean isNotifyOnMoveUnlock() {
        return notifyOnMoveUnlock;
    }

    public String getBypassPermission() {
        return bypassPermission;
    }

    public static AntiBotChatPlugin get() {
        return instance;
    }
}
