package com.gabrielgamaalves.amariajuana.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.gabrielgamaalves.amariajuana.data.SmokeSavedData;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import com.gabrielgamaalves.amariajuana.registry.ModSounds;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JointItem extends Item {
    public static final int MAX_USES = 12;

    public static final int USE_DURATION = 40; // 2
    private static final int COOLDOWN_TICKS = 70; // 3.5

    private static final int SMOKE_MIN = 3;
    private static final int SMOKE_MAX = 12;

    private static final int STREAK_TIMEOUT_TICKS = (COOLDOWN_TICKS + USE_DURATION) * 4;
    private static final Map<UUID, SmokeStreak> SMOKE_STREAKS = new ConcurrentHashMap<>();

    private record SmokeStreak(int count, long lastTick) {
    }

    public JointItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);

        if (level instanceof ServerLevel server) {
            playSoundPlayer(server, player, ModSounds.SMOKING.get());
        }

        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public SoundEvent getBreakingSound() {
        return ModSounds.DISCARD.get();
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int ticks = USE_DURATION - timeLeft;
        if (ticks <= 0) {
            return;
        }

        finishPull(stack, entity, level, ticks);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        finishPull(stack, entity, level, USE_DURATION);
        return stack;
    }

    private static void finishPull(ItemStack stack, LivingEntity entity, Level level, int ticks) {
        puff(level, entity, ticks);

        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(stack.getItem(), COOLDOWN_TICKS);
        }

        EquipmentSlot slot = entity.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND
                : EquipmentSlot.OFFHAND;

        boolean partial_smoked = ticks > (USE_DURATION / 3);
        boolean complete_smoked = ticks >= USE_DURATION;

        if (entity instanceof ServerPlayer player && partial_smoked) {
            stack.hurtAndBreak(1, entity, slot);
            SmokeSavedData.recordPuff(player);

            if (level instanceof ServerLevel server) {
                long gameTime = server.getServer().overworld().getGameTime();
                UUID id = player.getUUID();
                SmokeStreak previous = SMOKE_STREAKS.get(id);
                int streak = previous != null && gameTime - previous.lastTick() <= STREAK_TIMEOUT_TICKS
                        ? previous.count() + 1
                        : 1;

                if (streak >= 3) {
                    SMOKE_STREAKS.remove(id);
                    System.out.println("SMOKING_COUGH");

                    player.getCooldowns().addCooldown(stack.getItem(), COOLDOWN_TICKS + 20);
                    playSoundPlayer(server, player, ModSounds.SMOKING_COUGH.get());
                }
                else {
                    SMOKE_STREAKS.put(id, new SmokeStreak(streak, gameTime));
                    playSoundPlayer(server, player, ModSounds.EXHALE.get());
                }
            }
        }
    }

    private static void puff(Level level, LivingEntity entity, int ticks) {
        if (!(level instanceof ServerLevel server) || ticks <= 0) {
            return;
        }

        float charge = Math.min(1.0F, ticks / (float) USE_DURATION);
        int count = SMOKE_MIN + Math.round((SMOKE_MAX - SMOKE_MIN) * charge);

        Vec3 look = entity.getViewVector(1.0F);
        double x = entity.getX() + look.x * 0.35;
        double y = entity.getEyeY() - 0.1 + look.y * 0.35;
        double z = entity.getZ() + look.z * 0.35;

        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                x, y, z, count, 0.1, 0.1, 0.1, 0.01);
    }

    private static void playSoundPlayer(ServerLevel server, Player player, SoundEvent sound) {
        server.playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
