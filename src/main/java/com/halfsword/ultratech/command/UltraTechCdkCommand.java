package com.halfsword.ultratech.command;

import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModSoundEvents;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.function.Supplier;

public final class UltraTechCdkCommand {
    private static final String KILO_VISION5_CODE = "keilvision5";
    // Legacy command inputs are protocol aliases, not translated display text.
    private static final String LEGACY_KILO_VISION5_CODE = legacyInput(0x7926) + "ision5";
    private static final String LEGACY_KILO_VISION5_CODE_ALT = legacyInput(0x7926) + "vision5";
    private static final String KILO_VISION5_REDEEM_KEY = "ultratech_cdk_kilo_vision5";
    private static final CdkAudio[] AUDIO_CODES = {
            new CdkAudio("Amur Butter", "amur_butter", legacyInput(0x963f, 0x7a46, 0x5c14, 0x9ec4, 0x6cb9), ModSoundEvents.AMUR_BUTTER),
            new CdkAudio("Scales", "scales", legacyInput(0x9cde, 0x7247), ModSoundEvents.SCALES),
            new CdkAudio("Exactly Right", "exactly_right", legacyInput(0x4e00, 0x70b9, 0x90fd, 0x5bf9), ModSoundEvents.EXACTLY_RIGHT)
    };

    private UltraTechCdkCommand() {
    }

    public static void register(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(root("ultratechcdk"));
        dispatcher.register(root("utcdk"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> root(String name) {
        return Commands.literal(name)
                .then(Commands.argument("code", StringArgumentType.greedyString())
                        .executes(context -> redeem(context.getSource(), StringArgumentType.getString(context, "code"))))
                .then(Commands.literal("redeem")
                        .then(Commands.argument("code", StringArgumentType.greedyString())
                                .executes(context -> redeem(context.getSource(), StringArgumentType.getString(context, "code")))));
    }

    private static int redeem(CommandSourceStack source, String rawCode) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
            source.sendFailure(Component.translatable("message.ultratech.cdk.player_only"));
            return 0;
        }

        String code = rawCode == null ? "" : rawCode.trim();
        CdkAudio audio = audioFor(code);
        if (audio != null) {
            player.serverLevel().playSound(null, player.blockPosition(), audio.sound().get(), SoundSource.RECORDS, 1.0F, 1.0F);
            source.sendSuccess(() -> Component.translatable("message.ultratech.cdk.audio", audio.displayName()), false);
            return 1;
        }
        if (!isKiloVision5Code(code)) {
            source.sendFailure(Component.translatable("message.ultratech.cdk.invalid"));
            return 0;
        }

        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(KILO_VISION5_REDEEM_KEY)) {
            source.sendFailure(Component.translatable("message.ultratech.cdk.already_redeemed"));
            return 0;
        }

        ItemStack reward = new ItemStack(ModItems.KILO_VISION5.get());
        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
        data.putBoolean(KILO_VISION5_REDEEM_KEY, true);
        source.sendSuccess(() -> Component.translatable("message.ultratech.cdk.success", reward.getHoverName()), false);
        return 1;
    }

    private static boolean isKiloVision5Code(String code) {
        return KILO_VISION5_CODE.equalsIgnoreCase(code)
                || LEGACY_KILO_VISION5_CODE.equalsIgnoreCase(code)
                || LEGACY_KILO_VISION5_CODE_ALT.equalsIgnoreCase(code);
    }

    private static CdkAudio audioFor(String code) {
        for (CdkAudio audio : AUDIO_CODES) {
            if (audio.displayName().equalsIgnoreCase(code) || audio.englishName().equalsIgnoreCase(code)
                    || audio.legacyName().equalsIgnoreCase(code)) {
                return audio;
            }
        }
        return null;
    }

    private static String legacyInput(int... codePoints) {
        return new String(codePoints, 0, codePoints.length);
    }

    private record CdkAudio(String displayName, String englishName, String legacyName, Supplier<SoundEvent> sound) {
    }
}
