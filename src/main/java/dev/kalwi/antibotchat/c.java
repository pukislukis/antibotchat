package dev.kalwi.antibotchat;

import org.bukkit.event.player.PlayerMoveEvent;

import java.util.concurrent.TimeUnit;

public final class Util {
    private Util(){}

    public static boolean hasPositionChanged(PlayerMoveEvent e) {
        if (e.getFrom() == null || e.getTo() == null) return false;
        // Hanya cek perubahan koordinat (abaikan rotasi)
        return e.getFrom().getX() != e.getTo().getX()
                || e.getFrom().getY() != e.getTo().getY()
                || e.getFrom().getZ() != e.getTo().getZ();
    }

    public static String prettyDuration(long millis) {
        if (millis < 1000) return "1 detik";
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis);
        long minutes = seconds / 60;
        long remSec = seconds % 60;
        if (minutes > 0) {
            if (remSec == 0) return minutes + " menit";
            return minutes + " menit " + remSec + " detik";
        }
        return seconds + " detik";
    }
}
