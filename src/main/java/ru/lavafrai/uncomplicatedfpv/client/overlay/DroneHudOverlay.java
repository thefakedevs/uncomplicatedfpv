/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.client.RenderHelper
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.init.ModItems
 *  com.atsuishio.superbwarfare.tools.EntityFindUtil
 *  com.mojang.blaze3d.platform.GlStateManager$DestFactor
 *  com.mojang.blaze3d.platform.GlStateManager$SourceFactor
 *  com.mojang.blaze3d.platform.Window
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.gui.overlay.ForgeGui
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  org.joml.Matrix4f
 */
package ru.lavafrai.uncomplicatedfpv.client.overlay;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.joml.Matrix4f;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity;
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity;
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking;
import ru.lavafrai.uncomplicatedfpv.util.RebUtils;

@OnlyIn(value=Dist.CLIENT)
public final class DroneHudOverlay
implements IGuiOverlay {
    public static final String ID = "uncomplicatedfpv_drone_hud";
    private static final ResourceLocation TV_FRAME = UncomplicatedFpv.id("textures/overlay/tv_frame.png");
    private static final ResourceLocation CROSSHAIR = UncomplicatedFpv.id("textures/overlay/third_camera.png");
    private static final ResourceLocation NOISE_TEXTURE = UncomplicatedFpv.id("textures/overlay/noise.png");
    private static final int TARGETING_BRACKET_COLOR = -1;
    private static final int TEXT_COLOR = -1;
    private static final int BLACK_BAR_COLOR = -16777216;
    private static final int NOISE_TEXTURE_SIZE = 256;
    private static final int ANIMATION_SPEED = 2;
    private static final double LOW_SIGNAL_THRESHOLD = 0.08;
    private static int tickCounter = 0;
    private static final Set<UUID> SIGNAL_LOSS_REPORTED = new HashSet<UUID>();

    public void render(ForgeGui gui, GuiGraphics gfx, float partialTick, int screenWidth, int screenHeight) {
        Vec3 avatarPos;
        Minecraft mc = gui.getMinecraft();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        CameraType camera = mc.options.getCameraType();
        if (camera != CameraType.FIRST_PERSON && camera != CameraType.THIRD_PERSON_BACK) {
            return;
        }
        ItemStack monitor = player.getMainHandItem();
        if (!monitor.is((Item)ModItems.MONITOR.get())) {
            return;
        }
        if (!monitor.getOrCreateTag().getBoolean("Using")) {
            return;
        }
        if (!monitor.getOrCreateTag().getBoolean("Linked")) {
            return;
        }
        DroneEntity drone = EntityFindUtil.findDrone((Level)player.level(), (String)monitor.getOrCreateTag().getString("LinkedDrone"));
        if (!(drone instanceof AddonDroneEntity)) {
            return;
        }
        AddonDroneEntity addonDrone = (AddonDroneEntity)drone;
        if (addonDrone instanceof MavicDroneWithDropEntity || addonDrone instanceof MavicDroneNoDropEntity) {
            return;
        }
        int square = Math.min(screenWidth, screenHeight);
        int visibleWidth = (int)((float)square * 0.4f);
        int sideBarWidth = (screenWidth - visibleWidth) / 2;
        sideBarWidth = (int)((float)sideBarWidth * 0.65f * 0.65f);
        sideBarWidth = Math.max(sideBarWidth, 80);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Vec3 operatorPos = player.position();
        if (addonDrone != null && (avatarPos = addonDrone.getOperatorPosition()) != null) {
            operatorPos = avatarPos;
        }
        double distance = operatorPos.distanceTo(drone.position());
        double rebJammingFactor = this.getRebJammingFactor(addonDrone);
        double maxDistance = (Double)ServerConfig.FPV_MAX_DISTANCE.get();
        double signalPercent = Math.max(0.0, 1.0 - distance / maxDistance);
        signalPercent *= signalPercent;
        double signalStrength = Math.max(0.0, Math.min(1.0, signalPercent *= 1.0 - rebJammingFactor));
        int signal = (int)Math.max(0.0, Math.min(99.0, signalStrength * 100.0));
        this.renderFrameAndCrosshair(gfx, screenWidth, screenHeight);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        this.renderSideBars(gfx, screenWidth, screenHeight, sideBarWidth);
        this.renderTargetingBrackets(gfx, screenWidth, screenHeight, sideBarWidth);
        this.renderIndicators(gfx, screenWidth, screenHeight, sideBarWidth, drone, (Player)player, distance, monitor, signal);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        this.handleSignalLoss(addonDrone, signal);
        double rebInterferenceFactor = this.getRebInterferenceFactor(addonDrone);
        this.renderNoise(gfx, screenWidth, screenHeight, sideBarWidth, distance, partialTick, signal, signalStrength, rebInterferenceFactor);
        RenderSystem.depthMask((boolean)true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void handleSignalLoss(AddonDroneEntity drone, int signal) {
        UUID droneId = drone.getUUID();
        if (signal <= 0) {
            if (SIGNAL_LOSS_REPORTED.add(droneId)) {
                ModNetworking.reportSignalLost(droneId);
            }
        } else {
            SIGNAL_LOSS_REPORTED.remove(droneId);
        }
    }

    private void renderFrameAndCrosshair(GuiGraphics gfx, int screenWidth, int screenHeight) {
        gfx.blit(CROSSHAIR, screenWidth / 2 - 16, screenHeight / 2 - 16, 0.0f, 0.0f, 32, 32, 32, 32);
        float addW = (float)screenWidth / (float)screenHeight * 48.0f;
        float addH = (float)screenWidth / (float)screenHeight * 27.0f;
        RenderHelper.preciseBlit((GuiGraphics)gfx, (ResourceLocation)TV_FRAME, (float)(-addW / 2.0f), (float)(-addH / 2.0f), (float)10.0f, (float)0.0f, (float)0.0f, (float)((float)screenWidth + addW), (float)((float)screenHeight + addH), (float)((float)screenWidth + addW), (float)((float)screenHeight + addH));
    }

    private void renderNoise(GuiGraphics gfx, int screenWidth, int screenHeight, int sideBarWidth, double distance, float partialTick, int signal, double signalStrength, double rebInterferenceFactor) {
        if (!((Boolean)ServerConfig.FPV_ENABLE_NOISE_EFFECT.get()).booleanValue()) {
            return;
        }
        double minDistance = (Double)ServerConfig.FPV_NOISE_MIN_DISTANCE.get();
        double maxDistance = (Double)ServerConfig.FPV_NOISE_MAX_DISTANCE.get();
        double intensityMultiplier = (Double)ServerConfig.FPV_NOISE_INTENSITY_MULTIPLIER.get();
        double noise = 0.0;
        boolean isSignalLost = signalStrength <= 0.0;
        double lowSignalFactor = this.computeLowSignalFactor(signalStrength);
        double easedLowSignalFactor = this.smoothLowSignalFactor(lowSignalFactor);
        double criticalSignalFactor = this.computeCriticalSignalFactor(signalStrength);
        if (isSignalLost) {
            noise = 1.0;
        } else if (distance > minDistance && maxDistance > minDistance) {
            double norm = Math.min(1.0, (distance - minDistance) / (maxDistance - minDistance));
            noise = this.smoothstep(norm) * intensityMultiplier;
        }
        if (lowSignalFactor > 0.0) {
            double boosted = 0.1 * lowSignalFactor + 0.5 * easedLowSignalFactor;
            noise = Math.max(noise, boosted);
        }
        if (criticalSignalFactor > 0.0) {
            double criticalBoost = 0.55 + 0.45 * criticalSignalFactor;
            noise = Math.max(noise, Math.min(1.0, criticalBoost));
        }
        double rebNoise = rebInterferenceFactor * 0.35;
        noise = Math.min(1.0, noise + rebNoise);
        if ((noise = Math.min(1.0, noise)) <= 0.0) {
            return;
        }
        if (++tickCounter >= 2) {
            tickCounter = 0;
        }
        Minecraft mc = Minecraft.getInstance();
        float time = (mc.level != null ? (float)mc.level.getGameTime() + partialTick : 0.0f) * 0.05f;
        float alpha = this.calculateNoiseAlpha(noise, time, isSignalLost, easedLowSignalFactor, criticalSignalFactor);
        this.renderNoiseWithTexture(gfx, screenWidth, screenHeight, sideBarWidth, alpha, time, isSignalLost, easedLowSignalFactor, lowSignalFactor, criticalSignalFactor);
    }

    private float calculateNoiseAlpha(double intensity, float time, boolean isSignalLost, double lowSignalFactor, double criticalSignalFactor) {
        if (isSignalLost) {
            float pulse = (float)(0.5 + 0.5 * Math.sin((double)time * 0.5));
            float base = 0.9f;
            return Math.min(1.0f, base + 0.08f * pulse);
        }
        float pulse = (float)(0.5 + 0.5 * Math.sin((double)time * 0.2));
        float base = (float)intensity * 0.5f;
        float lowSignalBoost = (float)((double)0.2f * lowSignalFactor);
        float criticalBoost = (float)((double)0.35f * criticalSignalFactor);
        return Math.min(1.0f, base + (float)intensity * 0.25f * pulse + lowSignalBoost + criticalBoost);
    }

    private double computeLowSignalFactor(double signalStrength) {
        double normalized = (0.08 - signalStrength) / 0.08;
        normalized = Math.max(0.0, Math.min(1.0, normalized));
        return Math.pow(normalized, 1.2);
    }

    private double computeCriticalSignalFactor(double signalStrength) {
        double criticalThreshold = 0.05;
        double normalized = (criticalThreshold - signalStrength) / criticalThreshold;
        return Math.max(0.0, Math.min(1.0, normalized));
    }

    private double smoothLowSignalFactor(double factor) {
        if (factor <= 0.0) {
            return 0.0;
        }
        if (factor >= 1.0) {
            return 1.0;
        }
        return factor * factor * (3.0 - 2.0 * factor);
    }

    private double smoothstep(double x) {
        if (x <= 0.0) {
            return 0.0;
        }
        if (x >= 1.0) {
            return 1.0;
        }
        return x * x * x * (x * (x * 6.0 - 15.0) + 10.0);
    }

    private void renderNoiseWithTexture(GuiGraphics gfx, int screenWidth, int screenHeight, int sideBarWidth, float alpha, float time, boolean isSignalLost, double lowSignalFactor, double rawLowSignalFactor, double criticalSignalFactor) {
        float strength;
        boolean allowSecondaryLayer;
        int visibleX = sideBarWidth;
        int visibleWidth = screenWidth - 2 * sideBarWidth;
        int visibleHeight = screenHeight;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        double guiScale = window.getGuiScale();
        int scissorX = (int)((double)visibleX * guiScale);
        int scissorY = (int)((double)window.getHeight() - (double)visibleHeight * guiScale);
        int scissorW = (int)((double)visibleWidth * guiScale);
        int scissorH = (int)((double)visibleHeight * guiScale);
        RenderSystem.enableScissor((int)scissorX, (int)scissorY, (int)scissorW, (int)scissorH);
        int tilesX = screenWidth / 256 + 2;
        int tilesY = screenHeight / 256 + 2;
        int frame = (int)(time * 10.0f);
        int offsetX = (frame * 37 + frame * 13) % 256;
        int offsetY = (frame * 73 + frame * 19) % 256;
        this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX, offsetY);
        double severity = Math.max(rawLowSignalFactor, criticalSignalFactor);
        boolean bl = allowSecondaryLayer = isSignalLost || severity > 0.75;
        if (allowSecondaryLayer) {
            strength = isSignalLost ? alpha * 0.55f : alpha * (0.05f + 0.35f * (float)((severity - 0.75) / 0.25));
            if ((strength = Math.min(alpha * 0.5f, Math.max(0.0f, strength))) > 0.05f) {
                RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)strength);
                int frame2 = (int)(time * 8.0f);
                int offsetX2 = (frame2 * 41 + frame2 * 17) % 256;
                int offsetY2 = (frame2 * 67 + frame2 * 23) % 256;
                this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX2, offsetY2);
            }
        }
        if (isSignalLost) {
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)(alpha * 0.7f));
            int frame3 = (int)(time * 12.0f);
            int offsetX3 = (frame3 * 53 + frame3 * 29) % 256;
            int offsetY3 = (frame3 * 79 + frame3 * 31) % 256;
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX3, offsetY3);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)(alpha * 0.6f));
            int frame4 = (int)(time * 15.0f);
            int offsetX4 = (frame4 * 61 + frame4 * 37) % 256;
            int offsetY4 = (frame4 * 83 + frame4 * 43) % 256;
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX4, offsetY4);
            long seedBase = mc.level != null ? mc.level.getGameTime() * 37L : 0L;
            long seed = seedBase ^ (long)(time * 4096.0f);
            RandomSource random = RandomSource.create((long)seed);
            this.renderSignalLossScramble(gfx, visibleX, 0, visibleWidth, visibleHeight, random, 1.0f, true);
        } else if (severity > 0.9) {
            strength = (float)((double)0.1f + (double)0.7f * severity);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)Math.min(1.0f, alpha + strength * 0.1f));
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX, offsetY);
            long seedBase = mc.level != null ? mc.level.getGameTime() * 23L : 0L;
            long seed = seedBase ^ (long)(time * 2048.0f);
            RandomSource random = RandomSource.create((long)seed);
            this.renderSignalLossScramble(gfx, visibleX, 0, visibleWidth, visibleHeight, random, strength, false);
        }
        RenderSystem.disableScissor();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void renderSignalLossScramble(GuiGraphics gfx, int startX, int startY, int width, int height, RandomSource random, float strength, boolean fullLoss) {
        int bandHeight;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        for (int y = startY; y < startY + height; y += bandHeight) {
            int maxBand = fullLoss ? 18 : (int)(6.0f + strength * 20.0f);
            bandHeight = Math.min(3 + random.nextInt(Math.max(4, maxBand)), startY + height - y);
            int intensityBase = fullLoss ? 160 : 90;
            int intensityVariation = fullLoss ? 80 : (int)(120.0f * strength);
            int intensity = intensityBase + random.nextInt(Math.max(1, intensityVariation));
            if (!fullLoss && random.nextInt(6) == 0) {
                intensity = 40 + random.nextInt(60);
            }
            int alpha = Math.min(255, (int)(120.0f + 120.0f * strength));
            int color = alpha << 24 | intensity << 16 | intensity << 8 | intensity;
            int segments = fullLoss ? 1 + random.nextInt(3) : 1 + random.nextInt(2);
            for (int s = 0; s < segments; ++s) {
                int glitchWidth = Math.max(6, (int)((double)width * (fullLoss ? 0.6 + random.nextDouble() * 0.4 : 0.25 + (double)strength * random.nextDouble())));
                glitchWidth = Math.min(glitchWidth, width);
                int glitchStart = startX + random.nextInt(Math.max(1, width - glitchWidth + 1));
                gfx.fill(glitchStart, y, glitchStart + glitchWidth, y + bandHeight, color);
            }
        }
    }

    private void blitNoiseLayer(GuiGraphics gfx, int startX, int startY, int width, int height, int tilesX, int tilesY, int offsetX, int offsetY) {
        for (int x = -1; x < tilesX; ++x) {
            for (int y = -1; y < tilesY; ++y) {
                int px = startX + x * 256 - offsetX;
                int py = startY + y * 256 - offsetY;
                if (px + 256 <= startX || px >= startX + width || py + 256 <= startY || py >= startY + height) continue;
                gfx.blit(NOISE_TEXTURE, px, py, 0.0f, 0.0f, 256, 256, 256, 256);
            }
        }
    }

    private void renderSideBars(GuiGraphics gfx, int screenWidth, int screenHeight, int sideBarWidth) {
        if (sideBarWidth <= 0) {
            return;
        }
        gfx.fill(0, 0, sideBarWidth, screenHeight, -16777216);
        gfx.fill(screenWidth - sideBarWidth, 0, screenWidth, screenHeight, -16777216);
    }

    private void renderTargetingBrackets(GuiGraphics gfx, int screenWidth, int screenHeight, int sideBarWidth) {
        int visibleWidth = screenWidth - 2 * sideBarWidth;
        int centerX = screenWidth / 2;
        int bracketWidth = (int)((float)visibleWidth / 5.94f);
        int bracketHeight = screenHeight / 3;
        int top = screenHeight / 2 - bracketHeight / 2;
        int bottom = screenHeight / 2 + bracketHeight / 2;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f matrix = gfx.pose().last().pose();
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        this.drawDashedLine(buffer, matrix, centerX - bracketWidth, top, centerX - bracketWidth, bottom, 8, 4, -1);
        this.drawDashedLine(buffer, matrix, centerX + bracketWidth, top, centerX + bracketWidth, bottom, 8, 4, -1);
        BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)buffer.end());
    }

    private void drawDashedLine(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float x2, float y2, int dashLength, int dashGap, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float)Math.sqrt(dx * dx + dy * dy);
        if (length <= 0.0f) {
            return;
        }
        float step = dashLength + dashGap;
        int segments = (int)(length / step) + 1;
        for (int i = 0; i < segments; ++i) {
            float start = (float)i * step / length;
            float end = Math.min(1.0f, ((float)i * step + (float)dashLength) / length);
            float sx = x1 + dx * start;
            float sy = y1 + dy * start;
            float ex = x1 + dx * end;
            float ey = y1 + dy * end;
            buffer.vertex(matrix, sx, sy, 0.0f).color(color).endVertex();
            buffer.vertex(matrix, ex, ey, 0.0f).color(color).endVertex();
        }
    }

    private void renderIndicators(GuiGraphics gfx, int screenWidth, int screenHeight, int sideBarWidth, DroneEntity drone, Player player, double distance, ItemStack monitor, int signal) {
        Minecraft mc = Minecraft.getInstance();
        if (!(drone instanceof AddonDroneEntity)) {
            return;
        }
        String controllerUuid = (String)drone.getEntityData().get(DroneEntity.CONTROLLER);
        Player controller = null;
        if (!(controllerUuid == null || controllerUuid.isEmpty() || "undefined".equals(controllerUuid) || "none".equals(controllerUuid))) {
            controller = EntityFindUtil.findPlayer((Level)drone.level(), (String)controllerUuid);
        }
        if (controller == null) {
            String linked = monitor.getOrCreateTag().getString("LinkedDrone");
            if (drone.getStringUUID().equals(linked)) {
                controller = player;
            }
        }
        String callsign = controller != null ? controller.getDisplayName().getString() : "CROCUS";
        int centerX = screenWidth / 2;
        gfx.drawCenteredString(mc.font, (Component)Component.literal((String)callsign), centerX, screenHeight / 2 - 60, -1);
        String distanceText = String.format("%.1fm", distance);
        int distanceX = sideBarWidth + 10;
        gfx.drawString(mc.font, (Component)Component.literal((String)distanceText), distanceX, screenHeight - 60, -1, false);
        String signalText = String.format("%02d", signal);
        int signalTextX = screenWidth - sideBarWidth - 10;
        int signalY = screenHeight - 60;
        int signalTextWidth = mc.font.width(signalText);
        int signalIconX = (signalTextX -= signalTextWidth) - 25;
        this.renderSignalIcon(gfx, signalIconX, signalY, signal);
        gfx.drawString(mc.font, (Component)Component.literal((String)signalText), signalTextX, signalY, -1, false);
    }

    private void renderSignalIcon(GuiGraphics gfx, int x, int y, int signal) {
        int activeBars = 1;
        if (signal >= 25) {
            activeBars = 2;
        }
        if (signal >= 50) {
            activeBars = 3;
        }
        if (signal >= 75) {
            activeBars = 4;
        }
        int barWidth = 3;
        int barSpacing = 2;
        int[] barHeights = new int[]{4, 6, 8, 10};
        int maxBarHeight = 10;
        int iconBaseY = y + 1;
        for (int i = 0; i < 4; ++i) {
            int barX = x + i * (barWidth + barSpacing);
            int barHeight = barHeights[i];
            int barY = iconBaseY + (maxBarHeight - barHeight);
            int color = i < activeBars ? -1 : -8355712;
            gfx.fill(barX, barY, barX + barWidth, barY + barHeight, color);
        }
    }

    private double getRebJammingFactor(AddonDroneEntity drone) {
        return RebUtils.getRebFactor((Entity)drone);
    }

    private double getRebInterferenceFactor(AddonDroneEntity drone) {
        return RebUtils.getRebFactor((Entity)drone);
    }
}

