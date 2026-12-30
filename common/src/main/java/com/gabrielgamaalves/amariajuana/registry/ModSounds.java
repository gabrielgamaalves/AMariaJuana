package com.gabrielgamaalves.amariajuana.registry;

import com.gabrielgamaalves.amariajuana.AMariaJuana;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(AMariaJuana.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> SMOKING =
            SOUNDS.register("smoking", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(AMariaJuana.MOD_ID, "smoking")));

    public static final RegistrySupplier<SoundEvent> SMOKING_COUGH =
            SOUNDS.register("smoking_cough", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(AMariaJuana.MOD_ID, "smoking_cough")));

    public static final RegistrySupplier<SoundEvent> EXHALE =
            SOUNDS.register("exhale", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(AMariaJuana.MOD_ID, "exhale")));

    public static final RegistrySupplier<SoundEvent> DISCARD =
            SOUNDS.register("discard", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(AMariaJuana.MOD_ID, "discard")));

    private ModSounds() {
    }

    public static void register() {
        SOUNDS.register();
    }
}
