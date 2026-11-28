package com.reverentworlds.revsposmod.client;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.reverentworlds.revsposmod.client.XpNSoundsSFX.playAtBlockEntity;

// Utility class for Iron ping sfx
public final class IronXylophoneSFX {

    private IronXylophoneSFX() {
    }

    // Plays the default iron xylophone note block at block entity
    public static void playIronXylophone(BlockEntity blockEntity) {
        playIronXylophone(blockEntity, 1.0F, 1.0F);
    }

    // Plays the iron xylophone note block at block entity with volume and pitch controls
    public static void playIronXylophone(BlockEntity blockEntity, float volume, float pitch) {
        playAtBlockEntity(blockEntity, SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), volume, pitch);
    }

    // Plays the iron xylophone note block with varying note conjtrolls
    public static void playIronXylophoneNote(BlockEntity blockEntity, float volume, int note) {
        int clampedNote = Math.clamp(note, 0, 24);
        float pitch = (float) Math.pow(2.0, (clampedNote - 12) / 12.0);
        playAtBlockEntity(blockEntity, SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(), volume, pitch);
    }

}
