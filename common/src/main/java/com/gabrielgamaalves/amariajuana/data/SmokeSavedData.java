package com.gabrielgamaalves.amariajuana.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Dados de fumada do mundo inteiro, salvos em {@code data/amariajuana_smoke.dat}
 * no armazenamento do overworld (compartilhado entre dimensoes).
 *
 * <p>Cada jogador tem seu proprio {@link PlayerSmokeData} guardado por UUID, entao
 * adicionar novos dados e so estender {@link PlayerSmokeData} e o save/load daqui.
 */
public final class SmokeSavedData extends SavedData {
    private static final String DATA_NAME = "amariajuana_smoke";
    private static final SavedData.Factory<SmokeSavedData> FACTORY =
            new SavedData.Factory<>(SmokeSavedData::new, SmokeSavedData::load, null);

    private final Map<UUID, PlayerSmokeData> players = new HashMap<>();

    private SmokeSavedData() {
    }

    public static SmokeSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public PlayerSmokeData of(UUID uuid) {
        return players.computeIfAbsent(uuid, id -> new PlayerSmokeData());
    }

    public static PlayerSmokeData player(ServerPlayer player) {
        return get(player.serverLevel()).of(player.getUUID());
    }

    /** Registra uma puxada completa e marca os dados para o proximo save do mundo. */
    public static void recordPuff(ServerPlayer player) {
        MinecraftServer server = player.serverLevel().getServer();
        SmokeSavedData data = get(player.serverLevel());
        data.of(player.getUUID()).recordPuff(server.overworld().getGameTime());
        data.setDirty();
    }

    /** Define o nivel de chapado e marca os dados para o proximo save do mundo. */
    public static void setIntensityHigh(ServerPlayer player, int intensityHigh) {
        SmokeSavedData data = get(player.serverLevel());
        data.of(player.getUUID()).setIntensityHigh(intensityHigh);
        data.setDirty();
    }

    public  static int getIntensityHigh(ServerPlayer player) {
        return player(player).getIntensityHigh();
    }

    public static int getTotalPuffs(ServerPlayer player) {
        return player(player).getTotalPuffs();
    }

    public static int getPuffsInLastSeconds(ServerPlayer player, int seconds) {
        long gameTime = player.serverLevel().getServer().overworld().getGameTime();
        return player(player).getPuffsInLastSeconds(gameTime, seconds);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag playersTag = new CompoundTag();
        players.forEach((uuid, data) -> playersTag.put(uuid.toString(), data.save()));
        tag.put("players", playersTag);
        return tag;
    }

    private static SmokeSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        SmokeSavedData data = new SmokeSavedData();
        CompoundTag playersTag = tag.getCompound("players");

        for (String key : playersTag.getAllKeys()) {
            try {
                UUID uuid = UUID.fromString(key);
                data.players.put(uuid, PlayerSmokeData.load(playersTag.getCompound(key)));
            } catch (IllegalArgumentException ignored) {
                // UUID invalido no save: ignora a entrada em vez de quebrar o carregamento.
            }
        }

        return data;
    }
}
