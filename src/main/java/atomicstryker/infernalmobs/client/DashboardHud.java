package atomicstryker.infernalmobs.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.World;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.modifiers.MobModifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Lets players move, resize and hide the elite mob health bar in Dashboard's HUD editor. The only class using
 * Dashboard, so only call it while Dashboard is loaded.
 */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int NAME_TOP = 1;
    private static final int BAR_TOP = 12;
    private static final int MODIFIERS_TOP = 19;
    private static final int LINE_SPACING = 10;
    private static final String SAMPLE_MODIFIERS = "Fiery Weakness Exhaust Gravity";

    private static final HudElement HEALTH_BAR = new HudElement(
        "infernalmobs:health_bar",
        DashboardHud::getHealthBarBounds);

    private static String shownName;
    private static String[] shownModifiers;
    private static String sampleName = "";
    private static String[] sampleModifiers = {};

    private DashboardHud() {}

    public static void register() {
        HEALTH_BAR.setPreview(
            (screenWidth, screenHeight) -> HudRegistry
                .render(HEALTH_BAR, () -> drawPreview(screenWidth, screenHeight)));
        HEALTH_BAR.setActiveCheck(
            () -> !InfernalMobsCore.instance()
                .getIsHealthBarDisabled());
        HudRegistry.register(HEALTH_BAR);
    }

    /** False means the player hid the bar, so skip drawing it and do not call {@link #endRender()}. */
    public static boolean beginRender(ScaledResolution resolution, String name, String[] modifiers) {
        shownName = name;
        shownModifiers = modifiers;
        return HudRegistry.beginRender(HEALTH_BAR, resolution);
    }

    public static void endRender() {
        HudRegistry.endRender();
    }

    /** Vanilla's boss bar two thirds full, with a rare mob's name and modifiers, like in game. */
    private static void drawPreview(int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getMinecraft();
        int centerX = screenWidth / 2;
        int barX = centerX - BAR_WIDTH / 2;
        mc.getTextureManager()
            .bindTexture(Gui.icons);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.ingameGUI.drawTexturedModalRect(barX, BAR_TOP, 0, 74, BAR_WIDTH, BAR_HEIGHT);
        mc.ingameGUI.drawTexturedModalRect(barX, BAR_TOP, 0, 79, BAR_WIDTH * 2 / 3, BAR_HEIGHT);
        loadSample();
        drawCentered(mc.fontRenderer, sampleName, centerX, NAME_TOP, 0x2F96EB);
        for (int i = 0; i < sampleModifiers.length && sampleModifiers[i] != null; i++) {
            drawCentered(mc.fontRenderer, sampleModifiers[i], centerX, MODIFIERS_TOP + i * LINE_SPACING, 0xFFFFFF);
        }
    }

    /** Named by Infernal Mobs itself, on a zombie, once a world exists for it. */
    private static void loadSample() {
        World world = Minecraft.getMinecraft().theWorld;
        if (!sampleName.isEmpty() || world == null) {
            return;
        }
        MobModifier sample = InfernalMobsCore.instance()
            .stringToMobModifiers(SAMPLE_MODIFIERS);
        if (sample != null) {
            sampleName = sample.getEntityDisplayName(new EntityZombie(world));
            sampleModifiers = sample.getDisplayNames();
        }
    }

    /**
     * The name, the bar and up to three modifier lines, as wide as the widest of them. The real mob's while the bar
     * shows, otherwise the preview's.
     */
    private static HudBounds getHealthBarBounds(int screenWidth, int screenHeight) {
        boolean showing = HEALTH_BAR.isCurrentlyShowing() && shownName != null;
        if (!showing) {
            loadSample();
        }
        String name = showing ? shownName : sampleName;
        String[] modifiers = showing ? shownModifiers : sampleModifiers;

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = Math.max(BAR_WIDTH + 1, font.getStringWidth(name));
        int bottom = BAR_TOP + BAR_HEIGHT;
        for (int i = 0; i < modifiers.length && modifiers[i] != null; i++) {
            width = Math.max(width, font.getStringWidth(modifiers[i]));
            bottom = MODIFIERS_TOP + i * LINE_SPACING + font.FONT_HEIGHT;
        }
        return new HudBounds(screenWidth / 2 - width / 2, NAME_TOP, width, bottom - NAME_TOP);
    }

    private static void drawCentered(FontRenderer font, String text, int centerX, int y, int color) {
        font.drawStringWithShadow(text, centerX - font.getStringWidth(text) / 2, y, color);
    }
}
