/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.init.ModItems
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.registries.ForgeRegistries
 *  org.jetbrains.annotations.NotNull
 *  software.bernie.geckolib.cache.object.GeoBone
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 */
package ru.lavafrai.uncomplicatedfpv.client.renderer;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.client.model.AddonDroneModel;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity;
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AddonDroneRenderer<T extends AddonDroneEntity>
extends GeoEntityRenderer<T> {
    private static Field CURRENT_ITEM_FIELD = null;
    private static boolean currentItemFieldInitialized = false;
    private static Field DISPLAY_ENTITY_FIELD = null;
    private static boolean displayEntityFieldInitialized = false;

    public AddonDroneRenderer(EntityRendererProvider.Context context) {
        super(context, new AddonDroneModel());
        this.shadowRadius = 0.25f;
    }

    public RenderType getRenderType(T animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent((ResourceLocation)this.getTextureLocation(animatable));
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYaw(partialTicks)));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getBodyPitch(partialTicks)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getRoll(partialTicks)));
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    public void renderRecursively(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        String name = bone.getName();
        if (animatable instanceof FpvDroneEntity) {
            if (name.startsWith("snarad_")) {
                String currentAmmoType = this.getCurrentAmmoType(animatable);
                boolean shouldShow = false;
                if ("snarad_mortar".equals(name)) {
                    shouldShow = "superbwarfare:mortar_shell".equals(currentAmmoType);
                } else if ("snarad_rpg-7tbg".equals(name)) {
                    shouldShow = "superbwarfare:rpg_rocket_tbg".equals(currentAmmoType);
                } else if ("snarad_rpg-7vm".equals(name)) {
                    shouldShow = "superbwarfare:rpg_rocket_standard".equals(currentAmmoType);
                }
                boolean hasAmmo = this.hasAmmo(animatable);
                bone.setHidden(!hasAmmo || !shouldShow);
            }
        } else if ("snarad".equals(name)) {
            boolean hasAmmo = this.hasAmmo(animatable);
            bone.setHidden(!hasAmmo);
        }
        if ("granade1".equals(name) || "granade2".equals(name)) {
            if (animatable instanceof MavicDroneWithDropEntity) {
                boolean grenadeAttached = this.isGrenadeAttached(animatable);
                if (grenadeAttached) {
                    int ammo = this.getAmmoCount(animatable);
                    if ("granade1".equals(name)) {
                        bone.setHidden(ammo < 1);
                    } else if ("granade2".equals(name)) {
                        bone.setHidden(ammo < 2);
                    }
                } else {
                    bone.setHidden(true);
                }
            } else {
                bone.setHidden(true);
            }
        }
        if (!animatable.onGround() && AddonDroneRenderer.isRotorBone(name)) {
            bone.setRotY((float)(System.currentTimeMillis() % 36000000L) / 12.0f);
        }
        if ("camera".equals(name)) {
            float cameraPitch = this.getControllerPitch(animatable, partialTick);
            float clampedPitch = Mth.clamp((float)cameraPitch, (float)-90.0f, (float)90.0f);
            bone.setRotX((float)Math.toRadians(-clampedPitch));
        }
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private int getAmmoCount(T entity) {
        try {
            EntityDataAccessor<Integer> ammoAccessor = AddonDroneEntity.getAmmoAccessor();
            if (ammoAccessor != null) {
                return (Integer)entity.getEntityData().get(ammoAccessor);
            }
            try {
                Class vehicleEntityClass = DroneEntity.class.getSuperclass();
                if (vehicleEntityClass != null) {
                    Field ammoField = vehicleEntityClass.getDeclaredField("AMMO");
                    ammoField.setAccessible(true);
                    EntityDataAccessor ammoAccessorDirect = (EntityDataAccessor)ammoField.get(null);
                    if (ammoAccessorDirect != null) {
                        return (Integer)entity.getEntityData().get(ammoAccessorDirect);
                    }
                }
            }
            catch (Exception e2) {
                try {
                    Class<?> vehicleEntityClass = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
                    Field ammoField = vehicleEntityClass.getDeclaredField("AMMO");
                    ammoField.setAccessible(true);
                    EntityDataAccessor ammoAccessorDirect = (EntityDataAccessor)ammoField.get(null);
                    if (ammoAccessorDirect != null) {
                        return (Integer)entity.getEntityData().get(ammoAccessorDirect);
                    }
                }
                catch (Exception exception) {}
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return 0;
    }

    private boolean isGrenadeAttached(T entity) {
        try {
            EntityDataAccessor<String> displayEntityAccessor = AddonDroneEntity.getDisplayEntityAccessor();
            if (displayEntityAccessor != null) {
                String displayEntity = (String)entity.getEntityData().get(displayEntityAccessor);
                if (displayEntity != null && !displayEntity.isEmpty() && (displayEntity.contains("rgo_grenade") || displayEntity.equals("superbwarfare:rgo_grenade"))) {
                    return true;
                }
            } else if (!entity.level().isClientSide()) {
                ResourceLocation key;
                T droneEntity;
                ItemStack currentItem;
                AddonDroneRenderer.initCurrentItemField();
                if (CURRENT_ITEM_FIELD != null && (currentItem = (ItemStack)CURRENT_ITEM_FIELD.get(droneEntity = entity)) != null && !currentItem.isEmpty() && (key = ForgeRegistries.ITEMS.getKey(currentItem.getItem())) != null && "superbwarfare:rgo_grenade".equals(key.toString())) {
                    return true;
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return false;
    }

    private static synchronized void initCurrentItemField() {
        if (currentItemFieldInitialized) {
            return;
        }
        try {
            CURRENT_ITEM_FIELD = DroneEntity.class.getDeclaredField("currentItem");
            CURRENT_ITEM_FIELD.setAccessible(true);
            currentItemFieldInitialized = true;
        }
        catch (Exception e) {
            currentItemFieldInitialized = true;
        }
    }

    private static synchronized void initDisplayEntityField() {
        if (displayEntityFieldInitialized) {
            return;
        }
        try {
            DISPLAY_ENTITY_FIELD = DroneEntity.class.getDeclaredField("DISPLAY_ENTITY");
            DISPLAY_ENTITY_FIELD.setAccessible(true);
            displayEntityFieldInitialized = true;
        }
        catch (Exception e) {
            displayEntityFieldInitialized = true;
        }
    }

    private String getCurrentAmmoType(T entity) {
        try {
            String displayEntity;
            EntityDataAccessor<String> displayEntityAccessor;
            AddonDroneRenderer.initCurrentItemField();
            if (CURRENT_ITEM_FIELD != null) {
                try {
                    ResourceLocation key;
                    T droneEntity = entity;
                    ItemStack currentItem = (ItemStack)CURRENT_ITEM_FIELD.get(droneEntity);
                    if (currentItem != null && !currentItem.isEmpty() && (key = ForgeRegistries.ITEMS.getKey(currentItem.getItem())) != null) {
                        return key.toString();
                    }
                }
                catch (Exception droneEntity) {
                    // empty catch block
                }
            }
            if ((displayEntityAccessor = AddonDroneEntity.getDisplayEntityAccessor()) != null && (displayEntity = (String)entity.getEntityData().get(displayEntityAccessor)) != null && !displayEntity.isEmpty() && displayEntity.contains(":") && displayEntity.startsWith("superbwarfare:")) {
                return displayEntity;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return "";
    }

    private boolean hasAmmo(T entity) {
        AddonDroneRenderer.initCurrentItemField();
        AddonDroneRenderer.initDisplayEntityField();
        if (DISPLAY_ENTITY_FIELD != null) {
            try {
                EntityDataAccessor displayEntityAccessor = (EntityDataAccessor)DISPLAY_ENTITY_FIELD.get(null);
                SynchedEntityData data = entity.getEntityData();
                String displayEntity = (String)data.get(displayEntityAccessor);
                if (displayEntity != null && !displayEntity.isEmpty()) {
                    return true;
                }
            }
            catch (Exception displayEntityAccessor) {
                // empty catch block
            }
        }
        if (CURRENT_ITEM_FIELD != null) {
            try {
                T droneEntity = entity;
                ItemStack currentItem = (ItemStack)CURRENT_ITEM_FIELD.get(droneEntity);
                return currentItem != null && !currentItem.isEmpty();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        return false;
    }

    private static boolean isRotorBone(String name) {
        return "wingFL".equals(name) || "wingFR".equals(name) || "wingBL".equals(name) || "wingBR".equals(name) || "rotor_fl".equals(name) || "rotor_fr".equals(name) || "rotor_bl".equals(name) || "rotor_br".equals(name) || "rotor_left".equals(name) || "rotor_right".equals(name);
    }

    private float getControllerPitch(T animatable, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return 0.0f;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() == ModItems.MONITOR.get()) {
            String linkedDrone = mainHand.getOrCreateTag().getString("LinkedDrone");
            boolean isUsing = mainHand.getOrCreateTag().getBoolean("Using");
            boolean isLinked = mainHand.getOrCreateTag().getBoolean("Linked");
            if (isUsing && isLinked && linkedDrone.equals(animatable.getStringUUID())) {
                return Mth.lerp((float)partialTick, (float)player.xRotO, (float)player.getXRot());
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() != ModItems.MONITOR.get()) continue;
            String linkedDrone = stack.getOrCreateTag().getString("LinkedDrone");
            boolean isUsing = stack.getOrCreateTag().getBoolean("Using");
            boolean isLinked = stack.getOrCreateTag().getBoolean("Linked");
            if (!isUsing || !isLinked || !linkedDrone.equals(animatable.getStringUUID())) continue;
            return Mth.lerp((float)partialTick, (float)player.xRotO, (float)player.getXRot());
        }
        return 0.0f;
    }
}

