package net.mcobsession.blisssmp.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;

public class PuffGemHud implements HudRenderCallback {

    // Custom icon textures
    private static final Identifier DOUBLE_JUMP_ICON = Identifier.of(BlissSMP.MOD_ID, "textures/gui/ability_double_jump.png");
    private static final Identifier DASH_ICON = Identifier.of(BlissSMP.MOD_ID, "textures/gui/ability_dash.png");
    private static final Identifier BASH_ICON = Identifier.of(BlissSMP.MOD_ID, "textures/gui/ability_bash.png");

    private static final int ICON_SIZE = 12; // Smaller icons
    private static final int ICON_SPACING = 45; // Space between each ability display
    private static final int TEXT_OFFSET = 14; // Distance from icon to text

    public static void register() {
        HudRenderCallback.EVENT.register(new PuffGemHud());
    }

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) return;

        // Only show HUD if holding Puff Gem
        if (!isHoldingPuffGem(client)) {
            return;
        }

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        // Calculate center position (higher above hotbar)
        int baseY = screenHeight - 70; // Higher up from hotbar
        int baseX = screenWidth / 2;

        // Total width of 3 abilities
        int totalWidth = ICON_SPACING * 2; // 3 abilities - 1 gap
        int startX = baseX - (totalWidth / 2);

        // Get cooldown data from client tick handler
        CooldownData data = ClientKeybinds.getCooldownData();

        // Render only 3 abilities
        try {
            renderAbility(drawContext, client, startX, baseY, DOUBLE_JUMP_ICON, "Double Jump", data.doubleJumpReady, data.doubleJumpCooldown);
            renderAbility(drawContext, client, startX + ICON_SPACING, baseY, DASH_ICON, "Dash", data.dashReady, data.dashCooldown);
            renderAbility(drawContext, client, startX + ICON_SPACING * 2, baseY, BASH_ICON, "Bash", data.breezyBashReady, data.breezyBashCooldown);
        } catch (Exception e) {
            // If custom textures fail, render text-only fallback
            drawContext.drawText(client.textRenderer, "DJ: " + (data.doubleJumpReady ? "Ready" : data.doubleJumpCooldown + "s"),
                    startX, baseY, data.doubleJumpReady ? 0x55FF55 : 0xAAAAAA, true);
            drawContext.drawText(client.textRenderer, "Dash: " + (data.dashReady ? "Ready" : data.dashCooldown + "s"),
                    startX + ICON_SPACING, baseY, data.dashReady ? 0x55FF55 : 0xAAAAAA, true);
            drawContext.drawText(client.textRenderer, "Bash: " + (data.breezyBashReady ? "Ready" : data.breezyBashCooldown + "s"),
                    startX + ICON_SPACING * 2, baseY, data.breezyBashReady ? 0x55FF55 : 0xAAAAAA, true);
        }
    }

    private void renderAbility(DrawContext context, MinecraftClient client, int x, int y, Identifier icon, String name, boolean ready, int cooldownSeconds) {
        // Draw icon
        RenderSystem.enableBlend();

        if (!ready) {
            // Grey out icon when on cooldown
            RenderSystem.setShaderColor(0.4f, 0.4f, 0.4f, 1.0f);
        }

        context.drawTexture(icon, x, y, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        // Draw text
        String statusText = ready ? "Ready!" : cooldownSeconds + "s";
        int textColor = ready ? 0x55FF55 : 0xAAAAAA; // Green if ready, grey if not

        // Center text next to icon
        int textX = x + TEXT_OFFSET;
        int textY = y + (ICON_SIZE / 2) - 4; // Center vertically with icon

        // Draw text shadow for readability
        context.drawText(client.textRenderer, statusText, textX, textY, textColor, true);
    }

    private boolean isHoldingPuffGem(MinecraftClient client) {
        if (client.player == null) return false;
        String mainHand = client.player.getMainHandStack().getItem().toString();
        String offHand = client.player.getOffHandStack().getItem().toString();
        return mainHand.contains("puff_gem") || offHand.contains("puff_gem");
    }

    // Data class to hold cooldown information
    public static class CooldownData {
        public boolean doubleJumpReady = true;
        public boolean dashReady = true;
        public boolean breezyBashReady = true;

        public int doubleJumpCooldown = 0;
        public int dashCooldown = 0;
        public int breezyBashCooldown = 0;
    }
}