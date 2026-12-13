package com.halfsword.ultratech.content;

import com.halfsword.ultratech.UltraTech;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Development-only coverage for optional-mod audit eligibility. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class RuntimeRecipeVerifierGameTests {
    private RuntimeRecipeVerifierGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void recipeEligibilityRequiresEveryDependency(GameTestHelper helper) {
        for (boolean expected : new boolean[]{false, true}) {
            helper.assertFalse(RuntimeRecipeVerifier.expectedAtRuntime(expected,
                    List.of("enderio", "mysticalagriculture"), mod -> mod.equals("enderio")),
                    "A missing dependency must disable an optional recipe even with expected_runtime=true");
            helper.assertTrue(RuntimeRecipeVerifier.expectedAtRuntime(expected,
                    List.of("enderio", "mysticalagriculture"), mod -> true),
                    "Installed integrations must still be audited");
        }
        helper.assertTrue(RuntimeRecipeVerifier.expectedAtRuntime(true, List.of(), mod -> false),
                "Core recipes must remain mandatory without optional mods");
        helper.assertFalse(RuntimeRecipeVerifier.expectedAtRuntime(false, List.of(), mod -> true),
                "Explicitly non-runtime entries without dependencies must remain excluded");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void activeRecipesMatchTheManifest(GameTestHelper helper) {
        RuntimeRecipeVerifier.Verification result = RuntimeRecipeVerifier.verify(helper.getLevel().getServer());
        helper.assertTrue(result.expectedRecipeCount() > 0, "An empty manifest must not count as a successful audit");
        helper.assertTrue(result.clean(), "Active recipe audit failed: " + result.summary()
                + "; first finding=" + result.findings().stream().findFirst());
        helper.succeed();
    }
}
