package com.xmcraft.helpsignal.downed;

import java.util.UUID;

public class DownedPlayer {

    private final UUID uuid;
    private final int totalSeconds;
    private int remainingSeconds;
    private boolean rescuing;
    private UUID rescuer;

    public DownedPlayer(UUID uuid, int totalSeconds) {
        this.uuid = uuid;
        this.totalSeconds = totalSeconds;
        this.remainingSeconds = totalSeconds;
        this.rescuing = false;
        this.rescuer = null;
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getTotalSeconds() {
        return totalSeconds;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean isRescuing() {
        return rescuing;
    }

    public void setRescuing(boolean rescuing) {
        this.rescuing = rescuing;
    }

    public UUID getRescuer() {
        return rescuer;
    }

    public void setRescuer(UUID rescuer) {
        this.rescuer = rescuer;
    }

    public void tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
        }
    }

    public boolean isExpired() {
        return remainingSeconds <= 0;
    }
}
