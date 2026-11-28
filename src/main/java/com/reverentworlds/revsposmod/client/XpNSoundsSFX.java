package com.reverentworlds.revsposmod.client;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

// Utility class so I don't have to write long ahh code for simple minecraft sfx sounds
public final class XpNSoundsSFX {

    private XpNSoundsSFX() {
    }

    // Plays the xp orb pickup sound at a block entity
    public static void playXpPickup(BlockEntity blockEntity) {
        playXpPickup(blockEntity, 0.7F);
    }

    // Plays the xp orb pickup sound with volume control
    public static void playXpPickup(BlockEntity blockEntity, float volume) {
        Level level = blockEntity.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }

        float pitch = 0.9F + level.random.nextFloat() * 0.2F;
        playAtBlockEntity(blockEntity, SoundEvents.EXPERIENCE_ORB_PICKUP, volume, pitch);
    }

    // Plays the Level up minecraft sound at a block entity
    public static void playLevelUp(BlockEntity blockEntity) {
        playLevelUp(blockEntity, 0.7F);
    }

    // Level up minecraft sfx at block entity with controlls for volume
    public static void playLevelUp(BlockEntity blockEntity, float volume) {
        Level level = blockEntity.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }

        float pitch = 0.9F + level.random.nextFloat() * 0.2F;
        playAtBlockEntity(blockEntity, SoundEvents.PLAYER_LEVELUP, volume, pitch);
    }

    // Helper method to just play any note / SoundEvent, with extra settins
    public static void playAtBlockEntity(BlockEntity blockEntity, SoundEvent sound, float volume, float pitch) {
        Level level = blockEntity.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }

        level.playSound(
                null,
                blockEntity.getBlockPos(),
                sound,
                SoundSource.BLOCKS,
                volume,
                pitch
        );
    }

    // Helper method to just play any note / SoundEvent with default settings.
    public static void playAtBlockEntity(BlockEntity blockEntity, SoundEvent sound) {
        Level level = blockEntity.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }

        level.playSound(
                null,
                blockEntity.getBlockPos(),
                sound,
                SoundSource.BLOCKS,
                1.0f,
                0f
        );
    }
}
