package ru.lavafrai.uncomplicatedfpv.compat;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

public final class SbwVehicleCompat {
    private SbwVehicleCompat() {
    }

    public static int getEnergy(VehicleEntity vehicle) {
        return vehicle.getEnergy();
    }

    public static int getMaxEnergy(VehicleEntity vehicle) {
        return vehicle.getMaxEnergy();
    }

    public static void setEnergy(VehicleEntity vehicle, int energy) {
        vehicle.getEntityData().set(VehicleEntity.ENERGY, energy);
    }

    public static float getPower(VehicleEntity vehicle) {
        return vehicle.getEntityData().get(VehicleEntity.POWER);
    }

    public static void setPower(VehicleEntity vehicle, float power) {
        vehicle.getEntityData().set(VehicleEntity.POWER, power);
    }

    public static void resetControlInputs(VehicleEntity vehicle) {
        vehicle.setLeftInputDown(false);
        vehicle.setRightInputDown(false);
        vehicle.setForwardInputDown(false);
        vehicle.setBackInputDown(false);
        vehicle.setUpInputDown(false);
        vehicle.setDownInputDown(false);
    }

    public static void clampHealth(VehicleEntity vehicle) {
        vehicle.setHealth(vehicle.getHealth());
    }
}
