package com.halfsword.ultratech.sound;

import com.halfsword.ultratech.registry.ModSoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public final class KiloVision5Tune {
    private KiloVision5Tune() {
    }

    public static void start(ServerPlayer player) {
        player.serverLevel().playSound(null, player.blockPosition(), ModSoundEvents.MICROCONTROLLER_CHIPTUNE.get(),
                SoundSource.RECORDS, 1.0F, 1.0F);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.ultratech.kilo_vision5.play"), true);
    }
}
