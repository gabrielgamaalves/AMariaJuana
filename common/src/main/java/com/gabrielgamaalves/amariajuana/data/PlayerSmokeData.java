package com.gabrielgamaalves.amariajuana.data;

import net.minecraft.nbt.CompoundTag;

/**
 * Dados de fumada de um jogador, guardados no save do mundo.
 *
 * <p>Para novos dados no futuro, basta adicionar um campo e a chave correspondente
 * em {@link #save()} e {@link #load(CompoundTag)}. Chaves ausentes em saves antigos
 * sao lidas com valor zero/vazio, entao nao quebra save existente.
 */
public final class PlayerSmokeData {
    public static final int RETENTION_TICKS = 5 * (60 * 20) /** 5 minutos */;

    private static final String TAG_INTENSITY_HIGH = "intensity_high";
    private static final String TAG_TOTAL_PUFFS  = "total_puffs";
    private static final String TAG_RECENT_PUFFS = "recent_puffs";

    private static final int MAX_INTENSITY_HIGH = 4;

    private int intensityHigh;
    private int totalPuffs;
    private long[] recentPuffTicks = new long[0];


    public int getIntensityHigh() {
        return intensityHigh;
    }

    public void setIntensityHigh(int intensityHigh) {
        this.intensityHigh = Math.clamp(intensityHigh, 0, MAX_INTENSITY_HIGH);
    }

    public int getTotalPuffs() {
        return totalPuffs;
    }

    /** Puxadas completas na janela movel de {@code seconds} que termina em {@code gameTime}. */
    public int getPuffsInLastSeconds(long gameTime, int seconds) {
        long windowTicks = seconds * 20L;
        int count = 0;

        for (long tick : recentPuffTicks) {
            if ((gameTime - tick) < windowTicks) {
                count++;
            }
        }
        return count;
    }

    /** Registra uma puxada completa no tick informado do relogio do mundo. */
    void recordPuff(long gameTime) {
        totalPuffs++;

        int firstKept = 0;
        while (
                (firstKept < recentPuffTicks.length) && ((gameTime - recentPuffTicks[firstKept]) >= RETENTION_TICKS)
        ) {
            firstKept++;
        }

        long[] updated = new long[recentPuffTicks.length - firstKept + 1];

        System.arraycopy(recentPuffTicks, firstKept, updated, 0, recentPuffTicks.length - firstKept);
        updated[updated.length - 1] = gameTime;

        recentPuffTicks = updated;
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_INTENSITY_HIGH, intensityHigh);
        tag.putInt(TAG_TOTAL_PUFFS, totalPuffs);
        tag.putLongArray(TAG_RECENT_PUFFS, recentPuffTicks);

        return tag;
    }

    static PlayerSmokeData load(CompoundTag tag) {
        PlayerSmokeData data = new PlayerSmokeData();
        data.intensityHigh = Math.max(0, tag.getInt(TAG_INTENSITY_HIGH));
        data.totalPuffs = Math.max(0, tag.getInt(TAG_TOTAL_PUFFS));
        data.recentPuffTicks = tag.getLongArray(TAG_RECENT_PUFFS);

        return data;
    }
}
