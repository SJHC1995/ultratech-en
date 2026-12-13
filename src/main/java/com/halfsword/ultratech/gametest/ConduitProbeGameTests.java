package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.compat.top.TheOneProbeCompat;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Development-only optional-TOP adapter contract; native rendering is checked separately. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class ConduitProbeGameTests {
    private static final BlockPos POSITION = new BlockPos(2, 2, 2);
    private ConduitProbeGameTests() {}

    @GameTest(template = "inventory_safety", batch = "conduit_probe")
    public static void conduitProbeEmptyAndSingle(GameTestHelper h) {
        var bundle = bundle(h);
        IProbeInfoProvider provider = provider();
        var before = bundle.saveWithoutMetadata();
        Capture empty = capture(h, provider, ProbeMode.NORMAL);
        h.assertTrue(empty.items.isEmpty() && empty.text.isEmpty(), "Empty bundle invented installed contents");
        h.assertTrue(before.equals(bundle.saveWithoutMetadata()), "Reading empty TOP data mutated world state");
        install(bundle, ConduitKind.GAS, "steel");
        before = bundle.saveWithoutMetadata();
        for (ProbeMode mode : ProbeMode.values()) {
            Capture single = capture(h, provider, mode);
            h.assertTrue(single.items.size() == 1 && single.text.size() == 1 && single.rows == 1,
                    "Single conduit must have one compact identity row");
            ItemStack expected = bundle.installedConduitDrops().get(0);
            h.assertTrue(ItemStack.matches(single.items.get(0), expected)
                    && single.text.get(0).equals(expected.getHoverName()), "TOP used the wrong installed tier/kind");
            h.assertTrue(!single.pickRead, "Contents provider trusted picked-stack data instead of the server bundle");
        }
        h.assertTrue(before.equals(bundle.saveWithoutMetadata()), "TOP consumed contents or persisted display data");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_probe")
    public static void conduitProbeMixedModesRemainBounded(GameTestHelper h) {
        var bundle = bundle(h);
        install(bundle, ConduitKind.ITEM, "wooden");
        install(bundle, ConduitKind.ELECTRIC, "copper");
        install(bundle, ConduitKind.FLUID, "copper");
        install(bundle, ConduitKind.GAS, "steel");
        var before = bundle.saveWithoutMetadata();
        var provider = provider();
        for (ProbeMode mode : ProbeMode.values()) {
            Capture mixed = capture(h, provider, mode);
            h.assertTrue(mixed.items.size() == 4, "Mixed TOP data omitted or duplicated an installed kind");
            List<ItemStack> expected = bundle.installedConduitDrops();
            for (int i = 0; i < 4; i++) h.assertTrue(ItemStack.matches(expected.get(i), mixed.items.get(i)),
                    "Mixed TOP kind order or tier changed");
            h.assertTrue(mixed.text.get(0).equals(Component.translatable(
                    "top.ultratech.conduit_bundle.installed", 4, 4)), "Incorrect installed-count component");
            h.assertTrue(mode == ProbeMode.NORMAL ? mixed.rows == 1 && mixed.text.size() == 1
                    : mixed.rows == 4 && mixed.text.size() == 5, "TOP normal/extended layout is unbounded or missing names");
            h.assertTrue(!mixed.pickRead, "Mixed provider used untrusted pick-stack NBT");
        }
        h.assertTrue(before.equals(bundle.saveWithoutMetadata()), "Mixed probe modified installed conduits or side modes");
        // A stale/missing block entity must simply add nothing.
        h.setBlock(POSITION, net.minecraft.world.level.block.Blocks.AIR);
        Capture absent = capture(h, provider, ProbeMode.NORMAL);
        h.assertTrue(absent.items.isEmpty() && absent.text.isEmpty(), "Missing block entity fabricated probe content");
        h.succeed();
    }

    private static ConduitBundleBlockEntity bundle(GameTestHelper h) {
        h.setBlock(POSITION, ModBlocks.CONDUIT_BUNDLE.get());
        return (ConduitBundleBlockEntity) h.getBlockEntity(POSITION);
    }
    private static void install(ConduitBundleBlockEntity bundle, ConduitKind kind, String tier) {
        if (!bundle.addConduit(kind, ConduitTier.TIERS.stream().filter(t -> t.id().equals(tier)).findFirst().orElseThrow()))
            throw new IllegalStateException("Could not install TOP fixture conduit");
    }
    private static IProbeInfoProvider provider() {
        AtomicReference<IProbeInfoProvider> registered = new AtomicReference<>();
        ITheOneProbe top = (ITheOneProbe) Proxy.newProxyInstance(ITheOneProbe.class.getClassLoader(),
                new Class<?>[]{ITheOneProbe.class}, (proxy, method, args) -> {
                    if (method.getName().equals("registerProvider")) registered.set((IProbeInfoProvider) args[0]);
                    return null;
                });
        new TheOneProbeCompat.GetTheOneProbe().apply(top);
        return java.util.Objects.requireNonNull(registered.get());
    }
    private static final class Capture {
        final List<ItemStack> items = new ArrayList<>();
        final List<Component> text = new ArrayList<>();
        int rows;
        boolean pickRead;
    }
    private static Capture capture(GameTestHelper h, IProbeInfoProvider provider, ProbeMode mode) {
        Capture result = new Capture();
        IProbeInfo info = (IProbeInfo) Proxy.newProxyInstance(IProbeInfo.class.getClassLoader(),
                new Class<?>[]{IProbeInfo.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "item" -> result.items.add(((ItemStack) args[0]).copy());
                        case "text" -> result.text.add(((Component) args[0]).copy());
                        case "horizontal" -> result.rows++;
                        default -> { }
                    }
                    return proxy;
                });
        IProbeHitData hit = (IProbeHitData) Proxy.newProxyInstance(IProbeHitData.class.getClassLoader(),
                new Class<?>[]{IProbeHitData.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getPos")) return h.absolutePos(POSITION);
                    if (method.getName().equals("getPickBlock")) {
                        result.pickRead = true;
                        throw new AssertionError("Contents must come from server-owned state");
                    }
                    return null;
                });
        provider.addProbeInfo(mode, info, null, h.getLevel(), h.getBlockState(POSITION), hit);
        return result;
    }
}
