package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.ruins.RuinExplorationSavedData;
import com.halfsword.ultratech.ruins.RuinLocator;
import com.halfsword.ultratech.ruins.RuinSite;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class RuinsDetectorBlockEntity extends BlockEntity {
    private static final int RANGE = 12_800;
    private UUID owner;
    private int scanCooldown;
    private String target = "none";

    public RuinsDetectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RUINS_DETECTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RuinsDetectorBlockEntity detector) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (detector.scanCooldown-- > 0) {
            return;
        }
        detector.scanCooldown = 100;
        RuinSite site = RuinLocator.nearest(serverLevel, pos, RANGE);
        detector.target = site == null ? "none" : site.planet().id() + "@" + site.x() + "," + site.z();
        if (site != null && detector.owner != null) {
            RuinExplorationSavedData.get(serverLevel.getServer()).discover(detector.owner, site);
        }
        detector.setChanged();
    }

    public void setOwner(@Nullable Player player) {
        owner = player == null ? null : player.getUUID();
        setChanged();
    }

    public Component targetText() {
        return "none".equals(target)
                ? Component.translatable("message.ultratech.ruins.detector_none")
                : Component.literal(target);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
        tag.putInt("scan_cooldown", scanCooldown);
        tag.putString("target", target);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        scanCooldown = tag.getInt("scan_cooldown");
        target = tag.getString("target");
    }
}
