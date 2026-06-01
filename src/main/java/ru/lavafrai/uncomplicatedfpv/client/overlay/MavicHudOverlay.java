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
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferBuilder$RenderedBuffer
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  com.mojang.math.Axis
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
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
public class MavicHudOverlay
implements IGuiOverlay {
    public static final String ID = "uncomplicatedfpv_mavic_hud";
    private static final ResourceLocation TV_FRAME = UncomplicatedFpv.id("textures/overlay/tv_frame.png");
    private static final ResourceLocation CROSSHAIR = UncomplicatedFpv.id("textures/overlay/third_camera.png");
    private static final ResourceLocation NOISE_TEXTURE = UncomplicatedFpv.id("textures/overlay/noise.png");
    private static final int NOISE_TEXTURE_SIZE = 256;
    private static final int TEXT_COLOR = -1;
    private static final int SIGNAL_BAR_COLOR = -16711936;
    private static final int SIGNAL_BAR_EMPTY_COLOR = 0x66FFFFFF;
    private static final int COMPASS_COLOR = -1;
    private static final Set<UUID> SIGNAL_LOSS_REPORTED = new HashSet<UUID>();

    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Vec3 avatarPos;
        boolean isMavic;
        boolean firstPerson;
        Minecraft mc = gui.getMinecraft();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        boolean bl = firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON || Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
        if (!firstPerson) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked"))) {
            return;
        }
        DroneEntity drone = EntityFindUtil.findDrone((Level)player.level(), (String)stack.getOrCreateTag().getString("LinkedDrone"));
        if (drone == null) {
            return;
        }
        boolean bl2 = isMavic = drone instanceof MavicDroneWithDropEntity || drone instanceof MavicDroneNoDropEntity;
        if (!isMavic) {
            return;
        }
        AddonDroneEntity addonDrone = null;
        if (drone instanceof AddonDroneEntity) {
            addonDrone = (AddonDroneEntity)drone;
        }
        Vec3 operatorPos = player.position();
        if (addonDrone != null && (avatarPos = addonDrone.getOperatorPosition()) != null) {
            operatorPos = avatarPos;
        }
        Vec3 dronePos = drone.position();
        double distance = operatorPos.distanceTo(dronePos);
        double altitude = drone.getY();
        double speed = drone.getDeltaMovement().length() * 20.0;
        float yaw = Mth.lerp((float)partialTick, (float)drone.yRotO, (float)drone.getYRot());
        double rebJammingFactor = addonDrone != null ? this.getRebJammingFactor(addonDrone) : 0.0;
        double maxDistance = (Double)ServerConfig.MAVIC_MAX_DISTANCE.get();
        double signalLossDistance = (Double)ServerConfig.MAVIC_SIGNAL_LOSS_DISTANCE.get();
        double signalPercent = 1.0;
        if (distance > signalLossDistance && maxDistance > signalLossDistance) {
            double norm = Math.min(1.0, (distance - signalLossDistance) / (maxDistance - signalLossDistance));
            signalPercent = 1.0 - norm;
            signalPercent *= signalPercent;
        }
        int signalLevel = this.calculateSignalLevel(signalPercent *= 1.0 - rebJammingFactor);
        if (addonDrone != null) {
            this.handleMavicSignalLoss(addonDrone, signalLevel);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask((boolean)false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.renderTvFrameAndCrosshair(guiGraphics, screenWidth, screenHeight);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        this.renderSignalBars(guiGraphics, screenWidth, screenHeight, signalLevel);
        this.renderCompass(guiGraphics, screenWidth, screenHeight, yaw);
        this.renderInfo(guiGraphics, screenWidth, screenHeight, altitude, distance, speed);
        if (signalLevel == 0) {
            this.renderSignalLossWarning(guiGraphics, screenWidth, screenHeight, partialTick);
        }
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        double rebInterferenceFactor = addonDrone != null ? this.getRebInterferenceFactor(addonDrone) : 0.0;
        this.renderNoise(guiGraphics, screenWidth, screenHeight, distance, partialTick, signalPercent, rebInterferenceFactor);
        RenderSystem.depthMask((boolean)true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private int calculateSignalLevel(double signalPercent) {
        if (signalPercent >= 0.8) {
            return 5;
        }
        if (signalPercent >= 0.6) {
            return 4;
        }
        if (signalPercent >= 0.4) {
            return 3;
        }
        if (signalPercent >= 0.2) {
            return 2;
        }
        if (signalPercent > 0.0) {
            return 1;
        }
        return 0;
    }

    private void handleMavicSignalLoss(AddonDroneEntity drone, int signalLevel) {
        UUID droneId = drone.getUUID();
        if (signalLevel == 0) {
            if (SIGNAL_LOSS_REPORTED.add(droneId)) {
                ModNetworking.reportSignalLost(droneId);
            }
        } else {
            SIGNAL_LOSS_REPORTED.remove(droneId);
        }
    }

    private double getRebJammingFactor(AddonDroneEntity drone) {
        return RebUtils.getRebFactor((Entity)drone);
    }

    private double getRebInterferenceFactor(AddonDroneEntity drone) {
        return RebUtils.getRebFactor((Entity)drone);
    }

    private void renderNoise(GuiGraphics gfx, int screenWidth, int screenHeight, double distance, float partialTick, double signalPercent, double rebInterferenceFactor) {
        if (!((Boolean)ServerConfig.FPV_ENABLE_NOISE_EFFECT.get()).booleanValue()) {
            return;
        }
        double noise = 0.0;
        boolean isSignalLost = signalPercent <= 0.0;
        double lowSignalFactor = 0.0;
        noise = isSignalLost && rebInterferenceFactor > 0.0 ? 1.0 : rebInterferenceFactor * 0.65;
        if ((noise = Math.min(1.0, noise)) <= 0.0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float time = (mc.level != null ? (float)mc.level.getGameTime() + partialTick : 0.0f) * 0.05f;
        float alpha = this.calculateNoiseAlpha(noise, time, isSignalLost, lowSignalFactor);
        this.renderNoiseWithTexture(gfx, screenWidth, screenHeight, alpha, time, isSignalLost, lowSignalFactor);
    }

    private float calculateNoiseAlpha(double intensity, float time, boolean isSignalLost, double lowSignalFactor) {
        if (isSignalLost) {
            float pulse = (float)(0.5 + 0.5 * Math.sin((double)time * 0.5));
            float base = 0.75f;
            return Math.min(1.0f, base + 0.15f * pulse);
        }
        float pulse = (float)(0.5 + 0.5 * Math.sin((double)time * 0.2));
        float base = (float)intensity * 0.4f;
        float lowSignalBoost = (float)(0.25 * lowSignalFactor);
        return Math.min(1.0f, base + (float)intensity * 0.25f * pulse + lowSignalBoost);
    }

    private void renderNoiseWithTexture(GuiGraphics gfx, int screenWidth, int screenHeight, float alpha, float time, boolean isSignalLost, double lowSignalFactor) {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
        Minecraft mc = Minecraft.getInstance();
        int tilesX = screenWidth / 256 + 2;
        int tilesY = screenHeight / 256 + 2;
        int frame = (int)(time * 10.0f);
        int offsetX = (frame * 37 + frame * 13) % 256;
        int offsetY = (frame * 73 + frame * 19) % 256;
        this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX, offsetY);
        if (alpha > 0.25f) {
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)(alpha * 0.4f));
            int frame2 = (int)(time * 8.0f);
            int offsetX2 = (frame2 * 41 + frame2 * 17) % 256;
            int offsetY2 = (frame2 * 67 + frame2 * 23) % 256;
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX2, offsetY2);
        }
        if (isSignalLost) {
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)(alpha * 0.5f));
            int frame3 = (int)(time * 12.0f);
            int offsetX3 = (frame3 * 53 + frame3 * 29) % 256;
            int offsetY3 = (frame3 * 79 + frame3 * 31) % 256;
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX3, offsetY3);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)(alpha * 0.4f));
            int frame4 = (int)(time * 15.0f);
            int offsetX4 = (frame4 * 61 + frame4 * 37) % 256;
            int offsetY4 = (frame4 * 83 + frame4 * 43) % 256;
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX4, offsetY4);
            long seedBase = mc.level != null ? mc.level.getGameTime() * 37L : 0L;
            long seed = seedBase ^ (long)(time * 4096.0f);
            RandomSource random = RandomSource.create((long)seed);
            this.renderSignalLossScramble(gfx, 0, 0, screenWidth, screenHeight, random, 0.8f, true);
        } else if (lowSignalFactor > 0.0) {
            float strength = (float)(0.25 + 0.5 * lowSignalFactor);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)Math.min(1.0f, alpha + strength * 0.15f));
            this.blitNoiseLayer(gfx, 0, 0, screenWidth, screenHeight, tilesX, tilesY, offsetX, offsetY);
            long seedBase = mc.level != null ? mc.level.getGameTime() * 23L : 0L;
            long seed = seedBase ^ (long)(time * 2048.0f);
            RandomSource random = RandomSource.create((long)seed);
            this.renderSignalLossScramble(gfx, 0, 0, screenWidth, screenHeight, random, strength, false);
        }
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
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

    private void renderSignalLossScramble(GuiGraphics gfx, int startX, int startY, int width, int height, RandomSource random, float strength, boolean fullLoss) {
        int bandHeight;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        for (int y = startY; y < startY + height; y += bandHeight) {
            int maxBand = fullLoss ? 15 : (int)(5.0f + strength * 15.0f);
            bandHeight = Math.min(3 + random.nextInt(Math.max(4, maxBand)), startY + height - y);
            int intensityBase = fullLoss ? 120 : 70;
            int intensityVariation = fullLoss ? 60 : (int)(90.0f * strength);
            int intensity = intensityBase + random.nextInt(Math.max(1, intensityVariation));
            if (!fullLoss && random.nextInt(6) == 0) {
                intensity = 30 + random.nextInt(45);
            }
            intensity = Math.min(255, (int)((float)intensity * strength));
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buffer = tesselator.getBuilder();
            Matrix4f matrix = gfx.pose().last().pose();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            int color = intensity << 24 | 0xFFFFFF;
            buffer.vertex(matrix, (float)startX, (float)y, 0.0f).color(color).endVertex();
            buffer.vertex(matrix, (float)(startX + width), (float)y, 0.0f).color(color).endVertex();
            buffer.vertex(matrix, (float)(startX + width), (float)(y + bandHeight), 0.0f).color(color).endVertex();
            buffer.vertex(matrix, (float)startX, (float)(y + bandHeight), 0.0f).color(color).endVertex();
            BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)buffer.end());
        }
    }

    private void renderSignalBars(GuiGraphics guiGraphics, int screenWidth, int screenHeight, int signalLevel) {
        int x = 10;
        int y = 10;
        int barWidth = 4;
        int barSpacing = 2;
        int maxBars = 5;
        for (int i = 0; i < maxBars; ++i) {
            int barHeight = 3 + i * 2;
            int barX = x + i * (barWidth + barSpacing);
            int barY = y + (maxBars - i - 1) * 2;
            int color = i < signalLevel ? -16711936 : 0x66FFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, color);
        }
    }

    private void renderTvFrameAndCrosshair(GuiGraphics guiGraphics, int screenWidth, int screenHeight) {
        guiGraphics.blit(CROSSHAIR, screenWidth / 2 - 16, screenHeight / 2 - 16, 0.0f, 0.0f, 32, 32, 32, 32);
        int addW = screenWidth / screenHeight * 48;
        int addH = screenWidth / screenHeight * 27;
        this.renderTvFrame(guiGraphics, screenWidth, screenHeight, addW, addH);
    }

    private void renderTvFrame(GuiGraphics guiGraphics, int screenWidth, int screenHeight, int addW, int addH) {
        RenderHelper.preciseBlit((GuiGraphics)guiGraphics, (ResourceLocation)TV_FRAME, (float)((float)(-addW) / 2.0f), (float)((float)(-addH) / 2.0f), (float)10.0f, (float)0.0f, (float)0.0f, (float)(screenWidth + addW), (float)(screenHeight + addH), (float)(screenWidth + addW), (float)(screenHeight + addH));
    }

    private void renderCompass(GuiGraphics guiGraphics, int screenWidth, int screenHeight, float yaw) {
        int centerX = screenWidth / 2;
        int y = screenHeight - 100;
        int compassRadius = 50;
        float normalizedYaw = (yaw % 360.0f + 360.0f) % 360.0f;
        float northOffset = -normalizedYaw;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float)centerX, (float)y, 0.0f);
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(northOffset));
        guiGraphics.pose().translate((float)(-centerX), (float)(-y), 0.0f);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f matrix = guiGraphics.pose().last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        float arrowSize = 8.0f;
        buffer.vertex(matrix, (float)centerX, (float)(y - compassRadius), 0.0f).color(-1).endVertex();
        buffer.vertex(matrix, (float)centerX - arrowSize, (float)(y - compassRadius) + arrowSize * 2.0f, 0.0f).color(-1).endVertex();
        buffer.vertex(matrix, (float)centerX + arrowSize, (float)(y - compassRadius) + arrowSize * 2.0f, 0.0f).color(-1).endVertex();
        BufferUploader.drawWithShader((BufferBuilder.RenderedBuffer)buffer.end());
        Minecraft mc = Minecraft.getInstance();
        String northLabel = "N";
        int labelWidth = mc.font.width(northLabel);
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)northLabel), centerX - labelWidth / 2, y - compassRadius - 12, -1, false);
        guiGraphics.pose().popPose();
    }

    private void renderInfo(GuiGraphics guiGraphics, int screenWidth, int screenHeight, double altitude, double distance, double speed) {
        Minecraft mc = Minecraft.getInstance();
        int y = screenHeight - 80;
        int x = 10;
        int lineHeight = 12;
        int spacing = 2;
        String altitudeText = String.format("H: %.1fm", altitude);
        String distanceText = String.format("D: %.1fm", distance);
        String speedText = String.format("S: %.1fm/s", speed);
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)altitudeText), x, y, -1, false);
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)distanceText), x, y + lineHeight + spacing, -1, false);
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)speedText), x, y + (lineHeight + spacing) * 2, -1, false);
    }

    private void renderSignalLossWarning(GuiGraphics guiGraphics, int screenWidth, int screenHeight, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        String warningText = "\u041f\u041e\u0422\u0415\u0420\u042f \u0421\u0418\u0413\u041d\u0410\u041b\u0410";
        int textWidth = mc.font.width(warningText);
        Objects.requireNonNull(mc.font);
        int textHeight = 9;
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2 - 50;
        int paddingX = 20;
        int paddingY = 10;
        int bgWidth = textWidth + paddingX * 2;
        int bgHeight = textHeight + paddingY * 2;
        float time = (float)(mc.level != null ? mc.level.getGameTime() : 0L) + partialTick;
        float pulse = (float)((double)0.7f + (double)0.3f * Math.sin((double)time * 0.2));
        int bgAlpha = (int)(153.0f * pulse);
        int bgColor = bgAlpha << 24 | 0;
        guiGraphics.fill(centerX - bgWidth / 2, centerY - bgHeight / 2, centerX + bgWidth / 2, centerY + bgHeight / 2, bgColor);
        int textAlpha = (int)(255.0f * pulse);
        int textColor = textAlpha << 24 | 0xFF0000;
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)warningText), centerX - textWidth / 2 + 1, centerY - textHeight / 2 + 1, Integer.MIN_VALUE, false);
        guiGraphics.drawString(mc.font, (Component)Component.literal((String)warningText), centerX - textWidth / 2, centerY - textHeight / 2, textColor, false);
    }
}

