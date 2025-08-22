package dev.kalwi.antibotchat;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatGuardListener implements Listener {

    private final AntiBotChatPlugin plugin;
    private final Map<UUID, Long> firstJoinAllowedAt = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> movedSinceJoin = new ConcurrentHashMap<>();

    public ChatGuardListener(AntiBotChatPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();

        if (p.hasPermission(plugin.getBypassPermission())) {
            firstJoinAllowedAt.remove(p.getUniqueId());
            movedSinceJoin.put(p.getUniqueId(), true);
            return;
        }

        boolean firstTime = !p.hasPlayedBefore();
        if (firstTime) {
            long allowedAt = System.currentTimeMillis() + plugin.getFirstJoinWaitMillis();
            firstJoinAllowedAt.put(p.getUniqueId(), allowedAt);
        } else {
            firstJoinAllowedAt.remove(p.getUniqueId());
        }

        if (plugin.isRequireMoveOnJoin() && !firstTime) {
            movedSinceJoin.put(p.getUniqueId(), false);
        } else {
            movedSinceJoin.put(p.getUniqueId(), true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player p = event.getPlayer();
        if (p.hasPermission(plugin.getBypassPermission())) return;

        Boolean moved = movedSinceJoin.getOrDefault(p.getUniqueId(), true);
        if (!moved && Util.hasPositionChanged(event)) {
            movedSinceJoin.put(p.getUniqueId(), true);
            if (plugin.isNotifyOnMoveUnlock()) {
                p.sendMessage(plugin.messages().renderLegacy("moved-now-allowed"));
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onAsyncChat(AsyncPlayerChatEvent event) {
        Player p = event.getPlayer();
        if (p.hasPermission(plugin.getBypassPermission())) return;

        Long allowedAt = firstJoinAllowedAt.get(p.getUniqueId());
        if (allowedAt != null) {
            long now = System.currentTimeMillis();
            if (now < allowedAt) {
                long remain = allowedAt - now;
                String pretty = Util.prettyDuration(remain);
                event.setCancelled(true);
                p.sendMessage(plugin.messages().renderLegacy("no-chat-first-join", "time", pretty));
                return;
            } else {
                firstJoinAllowedAt.remove(p.getUniqueId());
            }
        }

        boolean canChat = movedSinceJoin.getOrDefault(p.getUniqueId(), true);
        if (!canChat) {
            event.setCancelled(true);
            p.sendMessage(plugin.messages().renderLegacy("no-chat-must-move"));
        }
    }
}
