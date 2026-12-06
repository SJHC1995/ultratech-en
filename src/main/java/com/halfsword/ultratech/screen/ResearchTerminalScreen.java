package com.halfsword.ultratech.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.client.state.ClientResearchState;
import com.halfsword.ultratech.content.IndustrialArchiveCatalog;
import com.halfsword.ultratech.content.ResearchKind;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import com.halfsword.ultratech.integration.IntegrationMode;
import com.halfsword.ultratech.menu.ResearchTerminalMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.network.ServerboundResearchSelectionPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.lwjgl.glfw.GLFW;

/**
 * Research terminal presentation based on the original UltraTech terminal
 * texture. Selection and search remain client-side; stage unlock behavior
 * continues to be owned by the server-side terminal block entity.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ResearchTerminalScreen extends AbstractContainerScreen<ResearchTerminalMenu> {
    private static final ResourceLocation BACKGROUND = UltraTech.id("textures/gui/research_terminal.png");
    private static final ResourceLocation LIST_ITEM_BASE = UltraTech.id("textures/gui/research_list_item_base.png");
    private static final ResourceLocation LIST_ITEM_UNAVAILABLE = UltraTech.id("textures/gui/research_list_item_unavailable.png");
    private static final ResourceLocation TERMINAL_ELEMENTS = UltraTech.id("textures/gui/research_terminal_elements.png");

    private static final int PANEL_W = 350;
    private static final int PANEL_H = 250;

    private static final int SEARCH_X = 3;
    private static final int SEARCH_Y = 28;
    private static final int SEARCH_W = 98;
    private static final int SEARCH_H = 16;
    private static final int LIST_X = 8;
    private static final int LIST_Y = 44;
    private static final int LIST_W = 98;
    private static final int LIST_ROW_W = 92;
    private static final int LIST_H = 198;
    private static final int LIST_ROW_H = 22;
    private static final int LIST_VISIBLE = 9;
    private static final int LIST_SCROLL_X = 100;
    private static final int LIST_SCROLL_Y = 44;
    private static final int LIST_SCROLL_H = 197;
    private static final int[] LIST_ROW_Y = {44, 67, 89, 111, 133, 155, 177, 199, 221};

    private static final int DETAIL_X = 112;
    private static final int DETAIL_Y = 44;
    private static final int DETAIL_W = 232;
    private static final int DETAIL_H = 118;
    private static final int DETAIL_SCROLL_X = 336;
    private static final int DETAIL_SCROLL_Y = 44;
    private static final int DETAIL_SCROLL_H = 117;
    private static final int ACTION_X = 315;
    private static final int ACTION_Y = 142;

    private static final int MONITOR_X = 112;
    private static final int MONITOR_Y = 166;
    private static final int MONITOR_W = 232;
    private static final int MONITOR_H = 78;
    private static final int STATUS_W = 68;
    private static final int MODE_X = 229;
    private static final int MODE_Y = 8;
    private static final int MODE_W = 110;
    private static final int MODE_H = 14;

    private int listScroll;
    private int detailScrollLines;
    private boolean draggingListScroll;
    private boolean draggingDetailScroll;
    private boolean archiveMode;
    private boolean searchFocused;
    private String searchQuery = "";
    private String selectedResearchId;
    private String hoveredResearchId;

    public ResearchTerminalScreen(ResearchTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = 0;
        inventoryLabelY = 0;
        selectedResearchId = UltraResearchCatalog.forStage(menu.queueStage()).id();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // JEI expects a modal screen to establish a dark background layer
        // before it renders its overlays. The terminal panel remains unchanged.
        renderBackground(graphics);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, PANEL_W, PANEL_H, PANEL_W, PANEL_H);
        drawTitle(graphics);
        drawModeToggle(graphics);
        drawSearch(graphics);
        if (archiveMode) {
            drawArchiveList(graphics, mouseX - leftPos, mouseY - topPos);
        } else {
            drawResearchList(graphics, mouseX - leftPos, mouseY - topPos);
        }
        drawDetailPanel(graphics);
        drawDetailScrollBar(graphics);
        drawStatusPanel(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // The terminal texture owns the panel and inventory framing.
    }

    private void drawTitle(GuiGraphics graphics) {
        drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.title"),
                leftPos + 10, topPos + 10, 112, 0xFFEDEDED);
    }

    private void drawModeToggle(GuiGraphics graphics) {
        int x = leftPos + MODE_X;
        int y = topPos + MODE_Y;
        int border = archiveMode ? 0xFF71D8FF : 0xFF797979;
        int fill = archiveMode ? 0xFF173A4C : 0xFF252525;
        graphics.fill(x, y, x + MODE_W, y + MODE_H, border);
        graphics.fill(x + 1, y + 1, x + MODE_W - 1, y + MODE_H - 1, fill);
        drawFitted(graphics, Component.translatable(archiveMode
                        ? "gui.ultratech.research_terminal.hypernet.mode_archive"
                        : "gui.ultratech.research_terminal.hypernet.mode_research"),
                x + 5, y + 4, MODE_W - 10, archiveMode ? 0xFFC3F1FF : 0xFFE1E1E1);
    }

    private void drawSearch(GuiGraphics graphics) {
        int x = leftPos + SEARCH_X;
        int y = topPos + SEARCH_Y;
        drawSearchGlyph(graphics, x + 5, y + 3);
        Component text = searchQuery.isEmpty()
                ? Component.translatable("gui.ultratech.research_terminal.hypernet.search")
                : Component.literal(searchQuery + (searchFocused && (System.currentTimeMillis() / 500L) % 2L == 0L ? "_" : ""));
        drawFitted(graphics, text, x + 22, y + 5, SEARCH_W - 26,
                searchQuery.isEmpty() ? 0xFF9A9A9A : 0xFFE6E6E6);
    }

    private void drawResearchList(GuiGraphics graphics, int mouseX, int mouseY) {
        List<UltraResearchCatalog.ResearchEntry> entries = visibleEntries();
        clampScroll(entries.size());
        hoveredResearchId = null;
        int x = leftPos + LIST_X;
        for (int row = 0; row < LIST_VISIBLE; row++) {
            int index = listScroll + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = topPos + LIST_ROW_Y[row];
            boolean hovered = mouseX >= LIST_X && mouseX < LIST_X + LIST_W - 6
                    && mouseY >= LIST_ROW_Y[row] && mouseY < LIST_ROW_Y[row] + LIST_ROW_H;
            if (hovered) {
                hoveredResearchId = entries.get(index).previewItem();
            }
            drawResearchRow(graphics, entries.get(index), x, rowY, hovered);
        }
        drawListScrollBar(graphics, entries.size(), leftPos + LIST_SCROLL_X, topPos + LIST_SCROLL_Y, LIST_SCROLL_H);
    }

    private void drawArchiveList(GuiGraphics graphics, int mouseX, int mouseY) {
        List<IndustrialArchiveCatalog.Entry> entries = visibleArchiveEntries();
        clampScroll(entries.size());
        hoveredResearchId = null;
        int x = leftPos + LIST_X;
        for (int row = 0; row < LIST_VISIBLE; row++) {
            int index = listScroll + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = topPos + LIST_ROW_Y[row];
            boolean hovered = mouseX >= LIST_X && mouseX < LIST_X + LIST_W - 6
                    && mouseY >= LIST_ROW_Y[row] && mouseY < LIST_ROW_Y[row] + LIST_ROW_H;
            if (hovered) {
                hoveredResearchId = entries.get(index).id();
            }
            drawArchiveRow(graphics, entries.get(index), x, rowY, hovered);
        }
        drawListScrollBar(graphics, entries.size(), leftPos + LIST_SCROLL_X, topPos + LIST_SCROLL_Y, LIST_SCROLL_H);
    }

    private void drawResearchRow(GuiGraphics graphics, UltraResearchCatalog.ResearchEntry entry, int x, int y, boolean hovered) {
        boolean selected = entry.id().equals(selectedResearchId);
        ResearchState state = researchState(entry);
        RowPalette palette = paletteFor(state, selected, hovered);

        if (state == ResearchState.BLOCKED) {
            graphics.blit(LIST_ITEM_UNAVAILABLE, x, y, 0, 0, LIST_ROW_W, LIST_ROW_H, LIST_ROW_W, LIST_ROW_H);
        } else if (state == ResearchState.RUNNING) {
            drawRunningResearchCard(graphics, x, y, menu.progressHundredths());
        } else {
            RenderSystem.setShaderColor(palette.tintRed(), palette.tintGreen(), palette.tintBlue(), 1.0F);
            graphics.blit(LIST_ITEM_BASE, x, y, 0, 0, LIST_ROW_W, LIST_ROW_H, LIST_ROW_W, LIST_ROW_H);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        graphics.renderItem(previewStack(entry), x, y + 3);
        drawScaledFitted(graphics, researchName(entry), x + 18, y + 3, LIST_W - 27,
                palette.primaryText(), 0.90F);
        drawScaledFitted(graphics, rowStatus(entry, state), x + 18, y + 14, LIST_W - 27,
                palette.secondaryText(), 0.75F);
    }

    /**
     * HyperNet-style in-progress card: the same circuit-card texture stays
     * visible on both sides, with green decoded coverage advancing from left
     * to right over the blue queued-work background.
     */
    private void drawRunningResearchCard(GuiGraphics graphics, int x, int y, int progressHundredths) {
        RenderSystem.setShaderColor(0.48F, 0.70F, 0.98F, 1.0F);
        graphics.blit(LIST_ITEM_BASE, x, y, 0, 0, LIST_ROW_W, LIST_ROW_H, LIST_ROW_W, LIST_ROW_H);

        int filledWidth = Math.max(0, Math.min(LIST_ROW_W,
                Math.round(LIST_ROW_W * progressHundredths / 10_000.0F)));
        if (filledWidth > 0) {
            graphics.enableScissor(x, y, x + filledWidth, y + LIST_ROW_H);
            RenderSystem.setShaderColor(0.58F, 0.93F, 0.60F, 1.0F);
            graphics.blit(LIST_ITEM_BASE, x, y, 0, 0, LIST_ROW_W, LIST_ROW_H, LIST_ROW_W, LIST_ROW_H);
            graphics.disableScissor();
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private Component rowStatus(UltraResearchCatalog.ResearchEntry entry, ResearchState state) {
        return switch (state) {
            case RUNNING -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_running",
                    menu.progressPercentText());
            case COMPLETE -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_complete");
            case AVAILABLE -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_available");
            case BLOCKED -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_blocked");
        };
    }

    private void drawArchiveRow(GuiGraphics graphics, IndustrialArchiveCatalog.Entry entry, int x, int y, boolean hovered) {
        boolean selected = entry.id().equals(selectedResearchId);
        RowPalette palette = hovered
                ? new RowPalette(0.68F, 0.88F, 1.0F, 0xFF17333C, 0xFF1C5968)
                : selected
                ? new RowPalette(0.38F, 0.57F, 1.0F, 0xFFE9F5FF, 0xFFBCE8FF)
                : new RowPalette(0.42F, 0.67F, 0.74F, 0xFFC2E7F0, 0xFF7EC4D4);
        RenderSystem.setShaderColor(palette.tintRed(), palette.tintGreen(), palette.tintBlue(), 1.0F);
        graphics.blit(LIST_ITEM_BASE, x, y, 0, 0, LIST_ROW_W, LIST_ROW_H, LIST_ROW_W, LIST_ROW_H);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        graphics.renderItem(previewStack(entry.id()), x, y + 3);
        drawScaledFitted(graphics, Component.literal(entry.title()), x + 18, y + 3, LIST_W - 27,
                palette.primaryText(), 0.90F);
        String kind = entry.hasDossier()
                ? (entry.dossierLabel().isBlank() ? "Industrial Archive" : entry.dossierLabel())
                : archiveKind(entry.kind());
        drawFitted(graphics, Component.literal(kind), x + 18, y + 13, LIST_W - 27, palette.secondaryText());
    }

    private RowPalette paletteFor(ResearchState state, boolean selected, boolean hovered) {
        if (hovered) {
            return new RowPalette(0.68F, 0.88F, 1.0F, 0xFF17333C, 0xFF1C5968);
        }
        if (state == ResearchState.RUNNING) {
            return new RowPalette(1.0F, 1.0F, 1.0F, 0xFF26342B, 0xFF245A39);
        }
        if (selected) {
            return new RowPalette(0.38F, 0.57F, 1.0F, 0xFFE9F5FF, 0xFFBCE8FF);
        }
        return switch (state) {
            case COMPLETE -> new RowPalette(0.64F, 0.93F, 0.66F, 0xFF173B1B, 0xFF1A5B27);
            case AVAILABLE -> new RowPalette(1.0F, 0.83F, 0.38F, 0xFF352705, 0xFF58420B);
            case BLOCKED -> new RowPalette(1.0F, 1.0F, 1.0F, 0xFF411315, 0xFF6D2023);
            case RUNNING -> throw new IllegalStateException("Running research palette must be resolved above.");
        };
    }

    private void drawListScrollBar(GuiGraphics graphics, int entryCount, int x, int y, int height) {
        graphics.fill(x, y, x + 5, y + height, 0xFF161616);
        graphics.fill(x + 1, y + 1, x + 4, y + height - 1, 0xFF3C3C3C);
        int thumbHeight = listThumbHeight(entryCount, height);
        int maxScroll = Math.max(0, entryCount - LIST_VISIBLE);
        int thumbY = y + (maxScroll == 0 ? 0 : listScroll * (height - thumbHeight) / maxScroll);
        int u = entryCount > LIST_VISIBLE ? 0 : 6;
        graphics.blit(TERMINAL_ELEMENTS, x, thumbY, u, 22, 5, thumbHeight, 256, 256);
    }

    private void drawDetailScrollBar(GuiGraphics graphics) {
        int x = leftPos + DETAIL_SCROLL_X;
        int y = topPos + DETAIL_SCROLL_Y;
        graphics.fill(x, y, x + 5, y + DETAIL_SCROLL_H, 0xFF161616);
        graphics.fill(x + 1, y + 1, x + 4, y + DETAIL_SCROLL_H - 1, 0xFF3C3C3C);
        int totalLines = detailLineCount();
        int visibleLines = detailVisibleLines();
        int maxScroll = Math.max(0, totalLines - visibleLines);
        int thumbHeight = detailThumbHeight(totalLines);
        int thumbY = y + (maxScroll == 0 ? 0
                : detailScrollLines * (DETAIL_SCROLL_H - thumbHeight) / maxScroll);
        graphics.blit(TERMINAL_ELEMENTS, x, thumbY, maxScroll > 0 ? 0 : 6, 22, 5, thumbHeight, 256, 256);
    }

    private void drawDetailPanel(GuiGraphics graphics) {
        if (archiveMode) {
            drawArchiveDetailPanel(graphics);
            return;
        }
        int x = leftPos + DETAIL_X;
        int y = topPos + DETAIL_Y;
        UltraResearchCatalog.ResearchEntry entry = selectedEntry();
        ResearchState state = researchState(entry);

        drawFitted(graphics, researchName(entry), x + 7, y + 6, 145, 0xFFF4F4F4);
        drawFitted(graphics, researchKindLabel(entry), x + 154, y + 6, 71, 0xFF8CE9D3);

        int descriptionColor = state == ResearchState.BLOCKED ? 0xFFFF5C5C : 0xFFE4E4E4;
        drawWrapped(graphics, detailDescription(entry, state), x + 7, y + 19, DETAIL_W - 14, 6,
                detailScrollLines, descriptionColor);
        drawScaledFitted(graphics, detailOutcome(entry, state), x + 7, y + 82, 187,
                detailOutcomeColor(state), 0.75F);

        drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.prerequisite",
                prerequisiteText(entry)), x + 7, y + 98, 192, 0xFFE9E9E9);
        drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.points",
                entry.researchPoints() == 0
                        ? Component.translatable("gui.ultratech.research_terminal.hypernet.initial")
                        : Component.literal(UltraResearchCatalog.researchPointDisplay(entry.researchPoints()))),
                x + 7, y + 109, 95, 0xFF5DEBFF);
        drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.compute_short",
                UltraResearchCatalog.computeDisplay(entry.minimumComputePerTick())),
                x + 104, y + 109, 96, 0xFF5DEBFF);
        if (!entry.requiredMods().isEmpty()) {
            drawFitted(graphics, integrationStatus(entry), x + 7, y + 120, 192,
                    integrationAvailable(entry) ? 0xFF66EF9E : 0xFFFFD45A);
        }
        drawDetailAction(graphics, entry, state);
    }

    private void drawArchiveDetailPanel(GuiGraphics graphics) {
        int x = leftPos + DETAIL_X;
        int y = topPos + DETAIL_Y;
        IndustrialArchiveCatalog.Entry entry = selectedArchiveEntry();
        String label = entry.dossierLabel().isBlank() ? archiveKind(entry.kind()) : entry.dossierLabel();

        drawFitted(graphics, Component.literal(entry.title()), x + 7, y + 6, 145, 0xFFF4F4F4);
        drawFitted(graphics, Component.literal(label), x + 154, y + 6, 71, 0xFF8CE9D3);
        drawWrapped(graphics, Component.literal(entry.body()), x + 7, y + 27, DETAIL_W - 14, 5,
                detailScrollLines, 0xFFE4E4E4);

        String headline = entry.dossierTitle().isBlank()
                ? entry.module().isBlank() ? entry.id() : entry.module()
                : entry.dossierTitle();
        drawFitted(graphics, Component.literal(headline), x + 7, y + 76, 187, 0xFFFFD45A);
        drawFitted(graphics, Component.literal(entry.scale().isBlank()
                        ? "Stage " + (entry.stage() <= 0 ? "Not indicated" : entry.stage())
                        : entry.scale()),
                x + 7, y + 94, 192, 0xFFE9E9E9);
        drawFitted(graphics, Component.literal(archiveMetrics(entry)), x + 7, y + 105, 192, 0xFF5DEBFF);
        drawArchiveIcon(graphics, leftPos + ACTION_X + 3, topPos + ACTION_Y + 3);
    }

    private String archiveMetrics(IndustrialArchiveCatalog.Entry entry) {
        if (entry.processTicks() > 0 && entry.energyPerTick() > 0) {
            return entry.processTicks() + " tick  |  " + entry.energyPerTick() + " FE/t";
        }
        if (entry.inputTankCapacity() > 0 || entry.outputTankCapacity() > 0) {
            return "FE/t" + entry.inputTankCapacity() + "/" + entry.outputTankCapacity() + " mB";
        }
        return entry.stage() > 0 ? "mB" + entry.stage() : "Archived";
    }

    private String archiveKind(String kind) {
        return switch (kind) {
            case "multiblock" -> "Multiple pieces of machinery";
            case "tech_representative" -> "Technical representation";
            case "fluid" -> "Industrial fluids";
            case "block" -> "Industrial Blocks";
            case "item" -> "Industrial goods";
            default -> "Industrial Archive";
        };
    }

    private Component detailDescription(UltraResearchCatalog.ResearchEntry entry, ResearchState state) {
        if (Screen.hasAltDown() && state != ResearchState.BLOCKED) {
            return Component.translatable(entry.archiveKey()).append(Component.literal(" "))
                    .append(Component.translatable(entry.quoteKey()).withStyle(ChatFormatting.GRAY));
        }
        return switch (state) {
            case BLOCKED -> Component.translatable("gui.ultratech.research_terminal.hypernet.blocked_detail");
            case COMPLETE -> Component.translatable(entry.completionKey()).append(Component.literal(" "))
                    .append(Component.translatable(entry.archiveKey()).withStyle(ChatFormatting.GRAY));
            default -> Component.translatable(entry.introKey()).append(Component.literal(" "))
                    .append(Component.translatable(entry.introDetailKey()));
        };
    }

    private Component detailOutcome(UltraResearchCatalog.ResearchEntry entry, ResearchState state) {
        return switch (state) {
            case RUNNING -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_running",
                    menu.progressPercentText());
            case COMPLETE -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_complete");
            case BLOCKED -> Component.translatable("gui.ultratech.research_terminal.hypernet.row_blocked");
            case AVAILABLE -> Component.translatable(entry.unlockKey());
        };
    }

    private int detailOutcomeColor(ResearchState state) {
        return switch (state) {
            case RUNNING, COMPLETE -> 0xFF66EF9E;
            case BLOCKED -> 0xFFFF6060;
            case AVAILABLE -> 0xFFFFD45A;
        };
    }

    private void drawDetailAction(GuiGraphics graphics, UltraResearchCatalog.ResearchEntry entry, ResearchState state) {
        int x = leftPos + ACTION_X;
        int y = topPos + ACTION_Y;
        boolean canStart = canStart(entry);
        int border = switch (state) {
            case RUNNING, COMPLETE -> 0xFFBFBFBF;
            case BLOCKED -> 0xFFB34D4D;
            case AVAILABLE -> canStart ? 0xFF68D880 : 0xFF7A7A7A;
        };
        graphics.fill(x, y, x + 18, y + 18, border);
        graphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF2B2B2B);
        switch (state) {
            case RUNNING -> drawTerminalIcon(graphics, x + 1, y + 1,
                    canStart ? 44 : 76);
            case COMPLETE -> drawTerminalIcon(graphics, x + 1, y + 1, 76);
            case BLOCKED -> drawTerminalIcon(graphics, x + 1, y + 1, 28);
            case AVAILABLE -> {
                if (canStart) {
                    drawTerminalIcon(graphics, x + 1, y + 1, 44);
                } else {
                    drawTerminalIcon(graphics, x + 1, y + 1, 12);
                }
            }
        }
    }

    private void drawProgressIcon(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 5, y, x + 9, y + 4, 0xFF5EE985);
        graphics.fill(x + 4, y + 4, x + 10, y + 10, 0xFF5EE985);
        graphics.fill(x + 5, y + 10, x + 9, y + 14, 0xFF5EE985);
        graphics.fill(x + 2, y + 1, x + 12, y + 2, 0xFFCEFFDB);
        graphics.fill(x + 2, y + 12, x + 12, y + 13, 0xFFCEFFDB);
    }

    private void drawDocumentIcon(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 2, y, x + 11, y + 14, 0xFFE7E7E7);
        graphics.fill(x + 3, y + 2, x + 9, y + 3, 0xFF3D3D3D);
        graphics.fill(x + 3, y + 5, x + 10, y + 6, 0xFF3D3D3D);
        graphics.fill(x + 3, y + 8, x + 9, y + 9, 0xFF3D3D3D);
        graphics.fill(x + 8, y, x + 11, y + 3, 0xFFB8B8B8);
    }

    private void drawArchiveIcon(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 2, y, x + 11, y + 14, 0xFF9DEBFF);
        graphics.fill(x + 3, y + 2, x + 9, y + 3, 0xFF173B45);
        graphics.fill(x + 3, y + 5, x + 10, y + 6, 0xFF173B45);
        graphics.fill(x + 3, y + 8, x + 9, y + 9, 0xFF173B45);
        graphics.fill(x + 8, y, x + 11, y + 3, 0xFF5ABFD9);
    }

    private void drawBlockedIcon(GuiGraphics graphics, int x, int y) {
        int red = 0xFFFF5353;
        graphics.fill(x + 4, y, x + 10, y + 1, red);
        graphics.fill(x + 2, y + 1, x + 4, y + 3, red);
        graphics.fill(x + 10, y + 1, x + 12, y + 3, red);
        graphics.fill(x + 1, y + 3, x + 3, y + 10, red);
        graphics.fill(x + 11, y + 3, x + 13, y + 10, red);
        graphics.fill(x + 2, y + 10, x + 4, y + 12, red);
        graphics.fill(x + 10, y + 10, x + 12, y + 12, red);
        graphics.fill(x + 4, y + 12, x + 10, y + 13, red);
        for (int offset = 0; offset < 9; offset++) {
            graphics.fill(x + 2 + offset, y + 10 - offset, x + 4 + offset, y + 12 - offset, red);
        }
    }

    private void drawCheckIcon(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 1, y + 7, x + 4, y + 10, 0xFF66EF8B);
        graphics.fill(x + 3, y + 9, x + 6, y + 12, 0xFF66EF8B);
        graphics.fill(x + 5, y + 6, x + 8, y + 10, 0xFF66EF8B);
        graphics.fill(x + 7, y + 3, x + 10, y + 7, 0xFF66EF8B);
        graphics.fill(x + 9, y + 1, x + 12, y + 5, 0xFF66EF8B);
    }

    private void drawMagnifierIcon(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x + 2, y, x + 8, y + 1, color);
        graphics.fill(x, y + 2, x + 1, y + 8, color);
        graphics.fill(x + 2, y + 8, x + 8, y + 9, color);
        graphics.fill(x + 8, y + 2, x + 9, y + 8, color);
        graphics.fill(x + 8, y + 8, x + 13, y + 10, color);
        graphics.fill(x + 11, y + 10, x + 13, y + 13, color);
    }

    private void drawStatusPanel(GuiGraphics graphics) {
        int x = leftPos + MONITOR_X;
        int y = topPos + MONITOR_Y;
        if (archiveMode) {
            drawArchiveStatusPanel(graphics, x, y);
            return;
        }
        UltraResearchCatalog.ResearchEntry entry = selectedEntry();
        graphics.fill(x, y, x + MONITOR_W, y + MONITOR_H, 0xFF777777);
        graphics.fill(x + 2, y + 2, x + MONITOR_W - 2, y + MONITOR_H - 2, 0xFF111111);
        graphics.fill(x + STATUS_W, y + 2, x + STATUS_W + 2, y + MONITOR_H - 2, 0xFF777777);

        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.online"),
                x + 4, y + 5, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.consume_label"),
                x + 4, y + 16, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.literal(UltraResearchCatalog.computeDisplay(entry.minimumComputePerTick())),
                x + 4, y + 25, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.output_label"),
                x + 4, y + 36, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.literal(menu.productionPerTickDisplay()),
                x + 4, y + 45, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.devices",
                menu.onlineDeviceCount()),
                x + 4, y + 57, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable(
                        "gui.ultratech.research_terminal.hypernet.mainline_required",
                        menu.completedBranchCount(), menu.requiredBranchCount()),
                x + 4, y + 68, STATUS_W - 8, 0xFFFFD45A, 0.80F);
        UltraResearchCatalog.ResearchEntry queuedEntry = UltraResearchCatalog.byId(ClientResearchState.activeResearchId())
                .orElseGet(() -> UltraResearchCatalog.forStage(menu.queueStage()));
        int decodeX = x + STATUS_W + 5;
        int decodeY = y + 5;
        int decodeW = MONITOR_W - STATUS_W - 10;
        int decodeH = MONITOR_H - 10;
        if (!menu.researchRequested()) {
            drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.decode_idle"),
                    decodeX, decodeY, decodeW, 0xFF56725C);
        } else if (menu.researchRequestRejected() || !menu.hasComputeSupply(queuedEntry.minimumComputePerTick())) {
            drawFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.decode_error"),
                    decodeX, decodeY, decodeW, 0xFFFF5656);
        } else {
            drawDecodeAnimation(graphics, decodeX, decodeY, decodeW, decodeH);
        }
    }

    private void drawArchiveStatusPanel(GuiGraphics graphics, int x, int y) {
        IndustrialArchiveCatalog.Entry entry = selectedArchiveEntry();
        graphics.fill(x, y, x + MONITOR_W, y + MONITOR_H, 0xFF777777);
        graphics.fill(x + 2, y + 2, x + MONITOR_W - 2, y + MONITOR_H - 2, 0xFF111111);
        graphics.fill(x + STATUS_W, y + 2, x + STATUS_W + 2, y + MONITOR_H - 2, 0xFF777777);

        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.archive_online"),
                x + 4, y + 5, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.archive_count_label"),
                x + 4, y + 16, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.literal(Integer.toString(IndustrialArchiveCatalog.entries().size())),
                x + 4, y + 25, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.archive_sync_label"),
                x + 4, y + 36, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.archive_sync_value"),
                x + 4, y + 45, STATUS_W - 8, 0xFF5DEBFF, 0.80F);
        drawScaledFitted(graphics, Component.translatable("gui.ultratech.research_terminal.hypernet.devices",
                menu.onlineDeviceCount()), x + 4, y + 57, STATUS_W - 8, 0xFF5DEBFF, 0.80F);

        int archiveX = x + STATUS_W + 5;
        int archiveY = y + 5;
        int archiveW = MONITOR_W - STATUS_W - 10;
        drawFitted(graphics, Component.literal(entry.hasDossier() ? entry.dossierTitle() : entry.title()),
                archiveX, archiveY, archiveW, 0xFF82DFFF);
        drawWrapped(graphics, Component.literal(entry.body()), archiveX, archiveY + 12, archiveW, 5, 0,
                0xFF5CCF7C);
    }

    private void drawDecodeAnimation(GuiGraphics graphics, int x, int y, int width, int height) {
        long frame = System.currentTimeMillis() / 160L;
        int lines = height / 9;
        for (int line = 0; line < lines; line++) {
            int color = line == lines - 1 && (frame & 1L) == 0L ? 0xFF9DFFB4 : 0xFF46D86C;
            drawFitted(graphics, Component.literal(decodeLine(frame, line)), x, y + line * 9, width, color);
        }
        int scanY = y + (int) (frame % Math.max(1, height));
        graphics.fill(x, scanY, x + width, scanY + 1, 0xFF3A9A4E);
    }

    private String decodeLine(long frame, int line) {
        final char[] alphabet = "0123456789ABCDEF:;<>[]{}+-*/".toCharArray();
        long state = frame * 1103515245L + line * 12345L + selectedEntry().stage() * 97L;
        StringBuilder builder = new StringBuilder(">");
        for (int index = 0; index < 20; index++) {
            state = state * 1664525L + 1013904223L;
            builder.append(alphabet[(int) ((state >>> 16) & 0x7FFFFFFF) % alphabet.length]);
            if (index == 3 || index == 9 || index == 15) {
                builder.append(' ');
            }
        }
        return builder.toString();
    }

    private void drawSearchGlyph(GuiGraphics graphics, int x, int y) {
        drawTerminalIcon(graphics, x - 2, y - 2, 60);
    }

    private void drawTerminalIcon(GuiGraphics graphics, int x, int y, int u) {
        graphics.blit(TERMINAL_ELEMENTS, x, y, u, 22, 16, 16, 256, 256);
    }

    private void drawWrapped(GuiGraphics graphics, Component component, int x, int y, int width, int maxLines,
                             int startLine, int color) {
        List<FormattedCharSequence> lines = font.split(component, width);
        int normalizedStart = Math.max(0, Math.min(Math.max(0, lines.size() - maxLines), startLine));
        for (int index = 0; index < maxLines && normalizedStart + index < lines.size(); index++) {
            graphics.drawString(font, lines.get(normalizedStart + index), x, y + index * 9, color, false);
        }
    }

    private int listThumbHeight(int entryCount, int height) {
        if (entryCount <= LIST_VISIBLE) {
            return 26;
        }
        return Math.max(14, Math.min(26, height * LIST_VISIBLE / entryCount));
    }

    private int detailThumbHeight(int totalLines) {
        int visibleLines = detailVisibleLines();
        if (totalLines <= visibleLines) {
            return 26;
        }
        return Math.max(14, Math.min(26, DETAIL_SCROLL_H * visibleLines / totalLines));
    }

    private int detailVisibleLines() {
        return archiveMode ? 5 : 6;
    }

    private int detailLineCount() {
        Component component;
        if (archiveMode) {
            component = Component.literal(selectedArchiveEntry().body());
        } else {
            component = detailDescription(selectedEntry(), researchState(selectedEntry()));
        }
        return Math.max(1, font.split(component, DETAIL_W - 14).size());
    }

    private void clampDetailScroll() {
        detailScrollLines = Math.max(0, Math.min(Math.max(0, detailLineCount() - detailVisibleLines()),
                detailScrollLines));
    }

    private void updateListScrollFromMouse(double mouseY) {
        int count = archiveMode ? visibleArchiveEntries().size() : visibleEntries().size();
        int maxScroll = Math.max(0, count - LIST_VISIBLE);
        int thumbHeight = listThumbHeight(count, LIST_SCROLL_H);
        int available = Math.max(1, LIST_SCROLL_H - thumbHeight);
        double local = mouseY - topPos - LIST_SCROLL_Y - thumbHeight / 2.0D;
        double clamped = Math.max(0.0D, Math.min(available, local));
        listScroll = maxScroll == 0 ? 0 : (int) Math.round(clamped * maxScroll / available);
        clampScroll(count);
    }

    private void updateDetailScrollFromMouse(double mouseY) {
        int totalLines = detailLineCount();
        int maxScroll = Math.max(0, totalLines - detailVisibleLines());
        int thumbHeight = detailThumbHeight(totalLines);
        int available = Math.max(1, DETAIL_SCROLL_H - thumbHeight);
        double local = mouseY - topPos - DETAIL_SCROLL_Y - thumbHeight / 2.0D;
        double clamped = Math.max(0.0D, Math.min(available, local));
        detailScrollLines = maxScroll == 0 ? 0 : (int) Math.round(clamped * maxScroll / available);
        clampDetailScroll();
    }

    private void drawFitted(GuiGraphics graphics, Component component, int x, int y, int width, int color) {
        String text = component.getString();
        if (font.width(text) > width) {
            text = font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))) + "...";
        }
        graphics.drawString(font, text, x, y, color, false);
    }

    private void drawScaledFitted(GuiGraphics graphics, Component component, int x, int y, int width,
                                  int color, float scale) {
        String text = component.getString();
        int unscaledWidth = Math.max(1, (int) (width / scale));
        if (font.width(text) > unscaledWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, unscaledWidth - font.width("..."))) + "...";
        }

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (int) mouseX - leftPos;
            int y = (int) mouseY - topPos;
            if (x >= MODE_X && x < MODE_X + MODE_W && y >= MODE_Y && y < MODE_Y + MODE_H) {
                archiveMode = !archiveMode;
                listScroll = 0;
                detailScrollLines = 0;
                searchFocused = false;
                selectFirstVisible();
                return true;
            }
            if (x >= SEARCH_X && x < SEARCH_X + SEARCH_W && y >= SEARCH_Y && y < SEARCH_Y + SEARCH_H) {
                searchFocused = true;
                return true;
            }
            if (x >= LIST_SCROLL_X && x < LIST_SCROLL_X + 5
                    && y >= LIST_SCROLL_Y && y < LIST_SCROLL_Y + LIST_SCROLL_H) {
                draggingListScroll = true;
                updateListScrollFromMouse(mouseY);
                return true;
            }
            if (x >= DETAIL_SCROLL_X && x < DETAIL_SCROLL_X + 5
                    && y >= DETAIL_SCROLL_Y && y < DETAIL_SCROLL_Y + DETAIL_SCROLL_H) {
                draggingDetailScroll = true;
                updateDetailScrollFromMouse(mouseY);
                return true;
            }
            if (x >= LIST_X && x < LIST_SCROLL_X && y >= LIST_Y && y < LIST_Y + LIST_H) {
                int row = rowAt(y);
                if (row < 0) {
                    return true;
                }
                int index = listScroll + row;
                if (archiveMode) {
                    List<IndustrialArchiveCatalog.Entry> entries = visibleArchiveEntries();
                    if (row >= 0 && index >= 0 && index < entries.size()) {
                        selectedResearchId = entries.get(index).id();
                        detailScrollLines = 0;
                        searchFocused = false;
                        return true;
                    }
                } else {
                    List<UltraResearchCatalog.ResearchEntry> entries = visibleEntries();
                    if (row >= 0 && index >= 0 && index < entries.size()) {
                        selectedResearchId = entries.get(index).id();
                        detailScrollLines = 0;
                        searchFocused = false;
                        return true;
                    }
                }
            }
            if (!archiveMode) {
                UltraResearchCatalog.ResearchEntry entry = selectedEntry();
                if (x >= ACTION_X && x < ACTION_X + 18 && y >= ACTION_Y && y < ACTION_Y + 18
                        && canStart(entry) && minecraft != null && minecraft.gameMode != null) {
                    ModNetwork.CHANNEL.sendToServer(new ServerboundResearchSelectionPacket(
                            menu.terminalPosition(), entry.id()));
                    return true;
                }
            }
            searchFocused = false;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && draggingListScroll) {
            updateListScrollFromMouse(mouseY);
            return true;
        }
        if (button == 0 && draggingDetailScroll) {
            updateDetailScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingListScroll || draggingDetailScroll)) {
            draggingListScroll = false;
            draggingDetailScroll = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int x = (int) mouseX - leftPos;
        int y = (int) mouseY - topPos;
        if (x >= LIST_X && x < LIST_SCROLL_X && y >= LIST_Y && y < LIST_Y + LIST_H) {
            listScroll -= (int) Math.signum(delta);
            clampScroll(archiveMode ? visibleArchiveEntries().size() : visibleEntries().size());
            return true;
        }
        if (x >= DETAIL_X && x < DETAIL_X + DETAIL_W
                && y >= DETAIL_Y && y < DETAIL_Y + DETAIL_H) {
            detailScrollLines -= (int) Math.signum(delta);
            clampDetailScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (searchFocused && searchQuery.length() < 32 && !Character.isISOControl(codePoint)) {
            searchQuery += codePoint;
            listScroll = 0;
            detailScrollLines = 0;
            selectFirstVisible();
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                listScroll = 0;
                detailScrollLines = 0;
                selectFirstVisible();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                searchFocused = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private List<UltraResearchCatalog.ResearchEntry> visibleEntries() {
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        return UltraResearchCatalog.researchEntries().stream()
                .filter(entry -> query.isEmpty() || researchName(entry).getString().toLowerCase(Locale.ROOT).contains(query)
                        || entry.id().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparingInt(UltraResearchCatalog.ResearchEntry::stage)
                        .thenComparing(UltraResearchCatalog.ResearchEntry::previewItem))
                .toList();
    }

    private List<IndustrialArchiveCatalog.Entry> visibleArchiveEntries() {
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        return IndustrialArchiveCatalog.entries().stream()
                .filter(entry -> query.isEmpty()
                        || entry.title().toLowerCase(Locale.ROOT).contains(query)
                        || entry.titleEn().toLowerCase(Locale.ROOT).contains(query)
                        || entry.id().toLowerCase(Locale.ROOT).contains(query)
                        || entry.dossierTitle().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    private UltraResearchCatalog.ResearchEntry selectedEntry() {
        return UltraResearchCatalog.researchEntries().stream()
                .filter(entry -> entry.id().equals(selectedResearchId))
                .findFirst()
                .orElseGet(() -> UltraResearchCatalog.forStage(menu.queueStage()));
    }

    private IndustrialArchiveCatalog.Entry selectedArchiveEntry() {
        return IndustrialArchiveCatalog.entries().stream()
                .filter(entry -> entry.id().equals(selectedResearchId))
                .findFirst()
                .orElseGet(() -> IndustrialArchiveCatalog.entries().isEmpty()
                        ? new IndustrialArchiveCatalog.Entry("", "Loading files", "Loading archive", 0, "", "",
                        "", "", "", "", "", 0, 0, 0, 0)
                        : IndustrialArchiveCatalog.entries().get(0));
    }

    private Component researchName(UltraResearchCatalog.ResearchEntry entry) {
        return Component.translatable(entry.titleKey());
    }

    private ItemStack previewStack(UltraResearchCatalog.ResearchEntry entry) {
        return previewStack(entry.previewItem());
    }

    private ItemStack previewStack(String itemId) {
        Item item = BuiltInRegistries.ITEM.get(UltraTech.id(itemId));
        return new ItemStack(item == null || item == Items.AIR ? Items.BARRIER : item);
    }

    private Component prerequisiteText(UltraResearchCatalog.ResearchEntry entry) {
        if (entry.prerequisites().isEmpty()) {
            return Component.translatable("gui.ultratech.research_terminal.hypernet.none");
        }
        MutableComponent result = Component.empty();
        for (int index = 0; index < entry.prerequisites().size(); index++) {
            if (index > 0) {
                result.append(Component.literal(", "));
            }
            result.append(friendlyPrerequisite(entry.prerequisites().get(index)));
        }
        return result;
    }

    private Component friendlyPrerequisite(String prerequisite) {
        if (prerequisite.startsWith("stage:")) {
            try {
                int stage = Integer.parseInt(prerequisite.substring("stage:".length()));
                return researchName(UltraResearchCatalog.forStage(stage));
            } catch (NumberFormatException ignored) {
                // Keep an unrecognized legacy prerequisite visible rather than hiding it.
            }
        }
        return UltraResearchCatalog.byId(prerequisite)
                .map(this::researchName)
                .orElseGet(() -> Component.literal(prerequisite));
    }

    private static Component researchKindLabel(UltraResearchCatalog.ResearchEntry entry) {
        return switch (entry.kind()) {
            case MAINLINE -> Component.translatable("gui.ultratech.research_terminal.hypernet.kind_mainline");
            case KEY_BRANCH -> Component.translatable(
                    "gui.ultratech.research_terminal.hypernet.kind_required",
                    entry.branchSlot(), 2);
            case MAGIC_INTEGRATION -> Component.translatable(
                    "gui.ultratech.research_terminal.hypernet.kind_magic_required",
                    entry.branchSlot(), 2);
            case ARCHIVE -> Component.translatable("gui.ultratech.research_terminal.hypernet.kind_archive");
        };
    }

    private static boolean integrationAvailable(UltraResearchCatalog.ResearchEntry entry) {
        return entry.requiredMods().stream().allMatch(IntegrationMode::has);
    }

    private static Component integrationStatus(UltraResearchCatalog.ResearchEntry entry) {
        return integrationAvailable(entry)
                ? Component.translatable("gui.ultratech.research_terminal.hypernet.magic_applied")
                : Component.translatable("gui.ultratech.research_terminal.hypernet.magic_theory_missing",
                String.join(", ", entry.requiredMods()));
    }

    private boolean canStart(UltraResearchCatalog.ResearchEntry entry) {
        if (entry == null || !entry.researchable() || entry.stage() > menu.terminalStageCap()) {
            return false;
        }
        ResearchState state = researchState(entry);
        return state == ResearchState.AVAILABLE
                || (state == ResearchState.RUNNING
                && menu.researchRequestRejected()
                && entry.id().equals(ClientResearchState.activeResearchId()));
    }

    private ResearchState researchState(UltraResearchCatalog.ResearchEntry entry) {
        if (!entry.researchable()) {
            return ResearchState.BLOCKED;
        }
        if (entry.id().equals(ClientResearchState.activeResearchId()) && menu.researchRequested()) {
            return ResearchState.RUNNING;
        }
        if (entry.stageMachine() && entry.stage() <= menu.unlockedStage()) {
            return ResearchState.COMPLETE;
        }
        if (!entry.stageMachine() && ClientResearchState.hasResearched(entry.id())) {
            return ResearchState.COMPLETE;
        }
        if (entry.stageMachine() && entry.stage() == menu.unlockedStage() + 1
                && entry.stage() <= menu.terminalStageCap() && menu.canRunResearch()
                && prerequisitesSatisfied(entry)) {
            return ResearchState.AVAILABLE;
        }
        if (!entry.stageMachine() && entry.stage() <= menu.unlockedStage()
                && entry.stage() <= menu.terminalStageCap() && prerequisitesSatisfied(entry)) {
            return ResearchState.AVAILABLE;
        }
        return ResearchState.BLOCKED;
    }

    private boolean prerequisitesSatisfied(UltraResearchCatalog.ResearchEntry entry) {
        for (String prerequisite : entry.prerequisites()) {
            if (prerequisite.startsWith("stage:")) {
                try {
                    int requiredStage = Integer.parseInt(prerequisite.substring("stage:".length()));
                    if (menu.unlockedStage() < requiredStage) {
                        return false;
                    }
                    continue;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            }
            UltraResearchCatalog.ResearchEntry required = UltraResearchCatalog.byId(prerequisite).orElse(null);
            if (required == null) {
                return false;
            }
            if (required.stageMachine()) {
                if (menu.unlockedStage() < required.stage()) {
                    return false;
                }
            } else if (!ClientResearchState.hasResearched(required.id())) {
                return false;
            }
        }
        return true;
    }

    private void clampScroll(int count) {
        listScroll = Math.max(0, Math.min(Math.max(0, count - LIST_VISIBLE), listScroll));
    }

    private int rowAt(int y) {
        for (int row = 0; row < LIST_VISIBLE; row++) {
            if (y >= LIST_ROW_Y[row] && y < LIST_ROW_Y[row] + LIST_ROW_H) {
                return row;
            }
        }
        return -1;
    }

    private void selectFirstVisible() {
        if (archiveMode) {
            List<IndustrialArchiveCatalog.Entry> entries = visibleArchiveEntries();
            if (!entries.isEmpty()) {
                selectedResearchId = entries.get(0).id();
            }
        } else {
            List<UltraResearchCatalog.ResearchEntry> entries = visibleEntries();
            if (!entries.isEmpty()) {
                selectedResearchId = entries.get(0).id();
            }
        }
    }

    private enum ResearchState {
        RUNNING,
        COMPLETE,
        AVAILABLE,
        BLOCKED
    }

    private record RowPalette(float tintRed, float tintGreen, float tintBlue, int primaryText, int secondaryText) {
    }
}
