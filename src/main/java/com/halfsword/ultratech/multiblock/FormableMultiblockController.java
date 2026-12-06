package com.halfsword.ultratech.multiblock;

import net.minecraft.network.chat.Component;

/**
 * Common lifecycle exposed to the assembly wrench and controller blocks.
 */
public interface FormableMultiblockController {
    MultiblockValidationResult attemptForm();

    void disassemble();

    boolean isFormed();

    void onControllerRemoved();

    void dropContents();

    Component getDisplayName();
}
