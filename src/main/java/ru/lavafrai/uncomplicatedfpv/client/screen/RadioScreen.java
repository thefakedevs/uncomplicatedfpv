/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.Button$OnPress
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.jetbrains.annotations.NotNull
 */
package ru.lavafrai.uncomplicatedfpv.client.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig;
import ru.lavafrai.uncomplicatedfpv.network.LaunchShahedPacket;
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking;

@OnlyIn(value=Dist.CLIENT)
public class RadioScreen
extends Screen {
    private static final int GUI_WIDTH = 240;
    private static final int GUI_HEIGHT = 250;
    private static final int COL_BACKGROUND = -183496688;
    private static final int COL_BORDER = -12566464;
    private static final int COL_TEXT_HEADER = -1;
    private static final int COL_TEXT_LABEL = -5592406;
    private static final int COL_TEXT_VALUE = -11141291;
    private static final int COL_ACCENT = -13421773;
    private static final int COL_ACCENT_HOVER = -11513776;
    private final int shahedEntityId;
    private final int initialX;
    private final int initialY;
    private final int initialZ;
    private final int droneX;
    private final int droneY;
    private final int droneZ;
    private EditBox xField;
    private EditBox yField;
    private EditBox zField;
    private EditBox speedField;
    private EditBox altitudeField;
    private Button launchButton;
    private Button evasiveButton;
    private boolean evasiveMode = false;
    private Button altMinus50;
    private Button altMinus10;
    private Button altPlus10;
    private Button altPlus50;
    private Button speedMinus;
    private Button speedPlus;

    public RadioScreen(int shahedEntityId, int initialX, int initialY, int initialZ, int droneX, int droneY, int droneZ) {
        super((Component)Component.translatable((String)"screen.uncomplicatedfpv.radio"));
        this.shahedEntityId = shahedEntityId;
        this.initialX = initialX;
        this.initialY = initialY;
        this.initialZ = initialZ;
        this.droneX = droneX;
        this.droneY = droneY;
        this.droneZ = droneZ;
    }

    protected void init() {
        super.init();
        int guiLeft = (this.width - 240) / 2;
        int guiTop = (this.height - 250) / 2;
        int centerX = guiLeft + 120;
        int startY = guiTop + 50;
        int fieldHeight = 16;
        int fieldWidth = 60;
        int spacing = 10;
        this.xField = new EditBox(this.font, centerX - fieldWidth - spacing - fieldWidth / 2, startY, fieldWidth, fieldHeight, (Component)Component.literal((String)"X"));
        this.xField.setMaxLength(10);
        this.xField.setValue(String.valueOf(this.initialX));
        this.xField.setFilter(this::isValidCoordinate);
        this.xField.setTextColor(-11141291);
        this.xField.setBordered(true);
        this.addRenderableWidget(this.xField);
        this.yField = new EditBox(this.font, centerX - fieldWidth / 2, startY, fieldWidth, fieldHeight, (Component)Component.literal((String)"Y"));
        this.yField.setMaxLength(10);
        this.yField.setValue(String.valueOf(this.initialY));
        this.yField.setFilter(this::isValidCoordinate);
        this.yField.setTextColor(-11141291);
        this.yField.setBordered(true);
        this.addRenderableWidget(this.yField);
        this.zField = new EditBox(this.font, centerX + fieldWidth / 2 + spacing, startY, fieldWidth, fieldHeight, (Component)Component.literal((String)"Z"));
        this.zField.setMaxLength(10);
        this.zField.setValue(String.valueOf(this.initialZ));
        this.zField.setFilter(this::isValidCoordinate);
        this.zField.setTextColor(-11141291);
        this.zField.setBordered(true);
        this.addRenderableWidget(this.zField);
        int btnY = startY + 22;
        int btnWidth = 55;
        int btnHeight = 16;
        int btnGap = 8;
        int totalBtnW = btnWidth * 3 + btnGap * 2;
        int btnStartX = centerX - totalBtnW / 2;
        this.addRenderableWidget(new MinimalButton(btnStartX, btnY, btnWidth, btnHeight, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.player"), b -> this.useCurrentPosition()));
        this.addRenderableWidget(new MinimalButton(btnStartX + btnWidth + btnGap, btnY, btnWidth, btnHeight, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.look"), b -> this.useLookPosition()));
        this.addRenderableWidget(new MinimalButton(btnStartX + (btnWidth + btnGap) * 2, btnY, btnWidth, btnHeight, (Component)Component.literal((String)"Y=64"), b -> this.yField.setValue("64")));
        int paramY = btnY + 32;
        int labelW = 80;
        int inputW = 40;
        int smallBtnW = 18;
        int altStartX = guiLeft + 10;
        this.altitudeField = new EditBox(this.font, altStartX + labelW, paramY, inputW, fieldHeight, (Component)Component.literal((String)"ALT"));
        this.altitudeField.setMaxLength(4);
        int defaultAlt = (int)Mth.clamp((double)80.0, (double)((Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get()), (double)((Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get()));
        this.altitudeField.setValue(String.valueOf(defaultAlt));
        this.altitudeField.setFilter(this::isValidInt);
        this.altitudeField.setTextColor(-11141291);
        this.altitudeField.setBordered(true);
        this.addRenderableWidget(this.altitudeField);
        int controlX = altStartX + labelW + inputW + 5;
        this.altMinus50 = new MinimalButton(controlX, paramY, smallBtnW, fieldHeight, (Component)Component.literal((String)"--"), b -> this.adjustAltitude(-50));
        this.altMinus10 = new MinimalButton(controlX + 20, paramY, smallBtnW, fieldHeight, (Component)Component.literal((String)"-"), b -> this.adjustAltitude(-10));
        this.altPlus10 = new MinimalButton(controlX + 40, paramY, smallBtnW, fieldHeight, (Component)Component.literal((String)"+"), b -> this.adjustAltitude(10));
        this.altPlus50 = new MinimalButton(controlX + 60, paramY, smallBtnW, fieldHeight, (Component)Component.literal((String)"++"), b -> this.adjustAltitude(50));
        this.addRenderableWidget(this.altMinus50);
        this.addRenderableWidget(this.altMinus10);
        this.addRenderableWidget(this.altPlus10);
        this.addRenderableWidget(this.altPlus50);
        int speedY = paramY + 30;
        this.speedField = new EditBox(this.font, altStartX + labelW, speedY, inputW, fieldHeight, (Component)Component.literal((String)"SPD"));
        this.speedField.setMaxLength(4);
        int defaultSpeed = (int)Mth.clamp((double)180.0, (double)((Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get()), (double)((Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get()));
        this.speedField.setValue(String.valueOf(defaultSpeed));
        this.speedField.setFilter(this::isValidFloat);
        this.speedField.setTextColor(-11141291);
        this.speedField.setBordered(true);
        this.addRenderableWidget(this.speedField);
        this.speedMinus = new MinimalButton(controlX, speedY, 39, fieldHeight, (Component)Component.literal((String)"-"), b -> this.adjustSpeed(-5));
        this.speedPlus = new MinimalButton(controlX + 41, speedY, 39, fieldHeight, (Component)Component.literal((String)"+"), b -> this.adjustSpeed(5));
        this.addRenderableWidget(this.speedMinus);
        this.addRenderableWidget(this.speedPlus);
        int actionY = speedY + 35;
        this.evasiveButton = new MinimalButton(guiLeft + 20, actionY, 200, 18, this.getEvasiveButtonText(), b -> this.toggleEvasive());
        this.addRenderableWidget(this.evasiveButton);
        this.launchButton = new MinimalButton(guiLeft + 20, guiTop + 250 - 30, 200, 20, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.launch").withStyle(ChatFormatting.BOLD), b -> this.onLaunch());
        this.addRenderableWidget(this.launchButton);
    }

    private void adjustAltitude(int delta) {
        try {
            int current = Integer.parseInt(this.altitudeField.getValue());
            int minAlt = ((Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get()).intValue();
            int maxAlt = ((Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get()).intValue();
            int newVal = Mth.clamp((int)(current + delta), (int)minAlt, (int)maxAlt);
            this.altitudeField.setValue(String.valueOf(newVal));
        }
        catch (NumberFormatException e) {
            int defaultAlt = (int)Mth.clamp((double)80.0, (double)((Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get()), (double)((Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get()));
            this.altitudeField.setValue(String.valueOf(defaultAlt));
        }
    }

    private void adjustSpeed(int delta) {
        try {
            float current = Float.parseFloat(this.speedField.getValue());
            float minSpeed = ((Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get()).floatValue();
            float maxSpeed = ((Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get()).floatValue();
            float newVal = Mth.clamp((float)(current + (float)delta), (float)minSpeed, (float)maxSpeed);
            this.speedField.setValue(String.valueOf((int)newVal));
        }
        catch (NumberFormatException e) {
            int defaultSpeed = (int)Mth.clamp((double)180.0, (double)((Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get()), (double)((Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get()));
            this.speedField.setValue(String.valueOf(defaultSpeed));
        }
    }

    private void useLookPosition() {
        HitResult hitResult;
        if (this.minecraft != null && this.minecraft.player != null && (hitResult = this.minecraft.player.pick(500.0, 0.0f, false)).getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult)hitResult;
            this.xField.setValue(String.valueOf(blockHit.getBlockPos().getX()));
            this.yField.setValue(String.valueOf(blockHit.getBlockPos().getY()));
            this.zField.setValue(String.valueOf(blockHit.getBlockPos().getZ()));
        }
    }

    private Component getEvasiveButtonText() {
        return this.evasiveMode ? Component.translatable((String)"screen.uncomplicatedfpv.radio.maneuver_on").withStyle(ChatFormatting.GREEN) : Component.translatable((String)"screen.uncomplicatedfpv.radio.maneuver_off").withStyle(ChatFormatting.RED);
    }

    private void toggleEvasive() {
        this.evasiveMode = !this.evasiveMode;
        this.evasiveButton.setMessage(this.getEvasiveButtonText());
    }

    private boolean isValidCoordinate(String text) {
        if (text.isEmpty() || text.equals("-")) {
            return true;
        }
        try {
            Integer.parseInt(text);
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isValidFloat(String text) {
        if (text.isEmpty()) {
            return true;
        }
        try {
            Float.parseFloat(text);
            return true;
        }
        catch (NumberFormatException e) {
            return text.equals(".");
        }
    }

    private boolean isValidInt(String text) {
        if (text.isEmpty() || text.equals("-")) {
            return true;
        }
        try {
            Integer.parseInt(text);
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    private void useCurrentPosition() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.xField.setValue(String.valueOf((int)this.minecraft.player.getX()));
            this.yField.setValue(String.valueOf((int)this.minecraft.player.getY()));
            this.zField.setValue(String.valueOf((int)this.minecraft.player.getZ()));
        }
    }

    private void onLaunch() {
        try {
            int x = this.parseCoordinate(this.xField.getValue());
            int y = this.parseCoordinate(this.yField.getValue());
            int z = this.parseCoordinate(this.zField.getValue());
            float speedKmh = this.parseFloat(this.speedField.getValue(), 180.0f);
            float altitude = this.parseFloat(this.altitudeField.getValue(), 80.0f);
            double maxDist = (Double)ServerConfig.SHAHED136_MAX_DISTANCE.get();
            if (this.calculateDistance() > maxDist) {
                return;
            }
            if (this.isSpeedInvalid()) {
                return;
            }
            if (this.isAltitudeInvalid()) {
                return;
            }
            double minSpeed = (Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get();
            double maxSpeed = (Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get();
            double minAlt = (Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get();
            double maxAlt = (Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get();
            speedKmh = Mth.clamp((float)speedKmh, (float)((float)minSpeed), (float)((float)maxSpeed));
            altitude = Mth.clamp((float)altitude, (float)((float)minAlt), (float)((float)maxAlt));
            float speedBlocksPerTick = speedKmh / 72.0f;
            ModNetworking.sendToServer(new LaunchShahedPacket(this.shahedEntityId, x, y, z, speedBlocksPerTick, altitude, this.evasiveMode));
            this.onClose();
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }

    private int parseCoordinate(String value) throws NumberFormatException {
        if (value.isEmpty() || value.equals("-")) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    private float parseFloat(String value, float defaultVal) {
        if (value.isEmpty()) {
            return defaultVal;
        }
        try {
            return Float.parseFloat(value);
        }
        catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private double calculateDistance() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return 0.0;
        }
        try {
            int tx = this.parseCoordinate(this.xField.getValue());
            int ty = this.parseCoordinate(this.yField.getValue());
            int tz = this.parseCoordinate(this.zField.getValue());
            double dx = tx - this.droneX;
            double dy = ty - this.droneY;
            double dz = tz - this.droneZ;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        catch (Exception e) {
            return 0.0;
        }
    }

    private double calculateETA() {
        double dist = this.calculateDistance();
        float speedKmh = this.parseFloat(this.speedField.getValue(), 180.0f);
        float speedBlocksPerSec = speedKmh / 72.0f * 20.0f;
        if (speedBlocksPerSec <= 0.0f) {
            return 0.0;
        }
        return dist / (double)speedBlocksPerSec;
    }

    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int guiLeft = (this.width - 240) / 2;
        int guiTop = (this.height - 250) / 2;
        graphics.fill(guiLeft, guiTop, guiLeft + 240, guiTop + 250, -183496688);
        graphics.renderOutline(guiLeft, guiTop, 240, 250, -12566464);
        graphics.fill(guiLeft, guiTop, guiLeft + 240, guiTop + 24, -15395563);
        graphics.fill(guiLeft, guiTop + 24, guiLeft + 240, guiTop + 25, -12566464);
        graphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.header"), this.width / 2, guiTop + 8, -1);
        int startY = guiTop + 50;
        this.drawLabelCentered(graphics, "X", this.xField.getX() + this.xField.getWidth() / 2, this.xField.getY() - 10);
        this.drawLabelCentered(graphics, "Y", this.yField.getX() + this.yField.getWidth() / 2, this.yField.getY() - 10);
        this.drawLabelCentered(graphics, "Z", this.zField.getX() + this.zField.getWidth() / 2, this.zField.getY() - 10);
        int btnY = startY + 22;
        int paramY = btnY + 32;
        int speedY = paramY + 30;
        graphics.drawString(this.font, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.alt"), guiLeft + 10, paramY + 4, -5592406, false);
        graphics.drawString(this.font, (Component)Component.translatable((String)"screen.uncomplicatedfpv.radio.spd"), guiLeft + 10, speedY + 4, -5592406, false);
        int statusY = guiTop + 250 - 60;
        double distance = this.calculateDistance();
        double maxDist = (Double)ServerConfig.SHAHED136_MAX_DISTANCE.get();
        if (distance > maxDist) {
            String warningStr = Component.translatable((String)"screen.uncomplicatedfpv.radio.warning.too_far", (Object[])new Object[]{(int)maxDist}).getString();
            graphics.drawCenteredString(this.font, warningStr, this.width / 2, statusY, -43691);
        } else if (this.isSpeedInvalid()) {
            double minSpeed = (Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get();
            double maxSpeed = (Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get();
            String warningStr = Component.translatable((String)"screen.uncomplicatedfpv.radio.warning.invalid_speed", (Object[])new Object[]{(int)minSpeed, (int)maxSpeed}).getString();
            graphics.drawCenteredString(this.font, warningStr, this.width / 2, statusY, -43691);
        } else if (this.isAltitudeInvalid()) {
            double minAlt = (Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get();
            double maxAlt = (Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get();
            String warningStr = Component.translatable((String)"screen.uncomplicatedfpv.radio.warning.invalid_alt", (Object[])new Object[]{(int)minAlt, (int)maxAlt}).getString();
            graphics.drawCenteredString(this.font, warningStr, this.width / 2, statusY, -43691);
        } else {
            double eta = this.calculateETA();
            String distStr = Component.translatable((String)"screen.uncomplicatedfpv.radio.dist", (Object[])new Object[]{String.format("%.1f", distance)}).getString();
            String etaStr = Component.translatable((String)"screen.uncomplicatedfpv.radio.eta", (Object[])new Object[]{String.format("%.2f", eta)}).getString();
            graphics.drawCenteredString(this.font, distStr + "   " + etaStr, this.width / 2, statusY, -5592406);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private boolean isSpeedInvalid() {
        float val = this.parseFloat(this.speedField.getValue(), 0.0f);
        double minSpeed = (Double)ServerConfig.SHAHED136_MIN_SPEED_KMH.get();
        double maxSpeed = (Double)ServerConfig.SHAHED136_MAX_SPEED_KMH.get();
        return (double)val < minSpeed || (double)val > maxSpeed;
    }

    private boolean isAltitudeInvalid() {
        float val = this.parseFloat(this.altitudeField.getValue(), 0.0f);
        double minAlt = (Double)ServerConfig.SHAHED136_MIN_ALTITUDE.get();
        double maxAlt = (Double)ServerConfig.SHAHED136_MAX_ALTITUDE.get();
        return (double)val < minAlt || (double)val > maxAlt;
    }

    private void drawLabelCentered(GuiGraphics graphics, String text, int x, int y) {
        graphics.drawCenteredString(this.font, text, x, y, -5592406);
    }

    public boolean isPauseScreen() {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.xField.isFocused() || this.yField.isFocused() || this.zField.isFocused() || this.speedField.isFocused() || this.altitudeField.isFocused()) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private class MinimalButton
    extends Button {
        public MinimalButton(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        }

        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int bgColor = this.active ? (this.isHoveredOrFocused() ? -11513776 : -13421773) : -14671840;
            int textColor = this.active ? -2039584 : -11184811;
            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bgColor);
            graphics.renderOutline(this.getX(), this.getY(), this.width, this.height, -12566464);
            graphics.drawCenteredString(RadioScreen.this.font, this.getMessage(), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, textColor);
        }
    }
}

