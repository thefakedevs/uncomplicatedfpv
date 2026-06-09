package ru.lavafrai.uncomplicatedfpv.config

import net.minecraftforge.common.ForgeConfigSpec

object ServerConfig {
    @JvmField var FPV_ENABLE_NOISE_EFFECT: ForgeConfigSpec.BooleanValue? = null
    @JvmField var FPV_NOISE_MIN_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_MAX_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_INTENSITY_MULTIPLIER: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_ANIMATION_SPEED: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_CHANGE_SPEED: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_SCALE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var FPV_NOISE_TILE_SIZE: ForgeConfigSpec.IntValue? = null
    @JvmField var FPV_MAX_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var NOISE_BLACKOUT_DISTANCE_PERCENT: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_OBSTRUCTIONS_ENABLED: ForgeConfigSpec.BooleanValue? = null
    @JvmField var SIGNAL_RECALC_INTERVAL_TICKS: ForgeConfigSpec.IntValue? = null
    @JvmField var SIGNAL_OBSTRUCTION_LOSS_MULTIPLIER: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_LINK_MARGIN_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_FADE_RANGE_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_QUALITY_SMOOTHING: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_FREQUENCY_MHZ: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_BASE_RAY_COUNT: ForgeConfigSpec.IntValue? = null
    @JvmField var SIGNAL_MAX_RAY_SEGMENTS: ForgeConfigSpec.IntValue? = null
    @JvmField var SIGNAL_DIFFRACTION_ENABLED: ForgeConfigSpec.BooleanValue? = null
    @JvmField var SIGNAL_DIFFRACTION_PENALTY_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SIGNAL_DIFFRACTION_OFFSET_BLOCKS: ForgeConfigSpec.DoubleValue? = null
    @JvmField var MAVIC_MAX_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var MAVIC_SIGNAL_LOSS_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_RADIUS: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_MINI_RADIUS: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_CUBE_SIZE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_MINI_CUBE_SIZE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_BACKPACK_CUBE_SIZE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_SIGNAL_LOSS_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_MINI_SIGNAL_LOSS_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var REB_BACKPACK_SIGNAL_LOSS_DB: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_MAX_DISTANCE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_EXPLOSION_DAMAGE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_EXPLOSION_RADIUS: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_MIN_SPEED_KMH: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_MAX_SPEED_KMH: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_MIN_ALTITUDE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_MAX_ALTITUDE: ForgeConfigSpec.DoubleValue? = null
    @JvmField var SHAHED136_CRUISE_ALTITUDE: ForgeConfigSpec.DoubleValue? = null

    @JvmStatic
    fun init(builder: ForgeConfigSpec.Builder) {
        builder.push("fpv_drone")
        builder.comment("Enable noise interference effect based on FPV drone distance")
        FPV_ENABLE_NOISE_EFFECT = builder.define("enable_noise_effect", true)
        builder.comment("Minimum distance (blocks) where noise starts appearing for FPV drone")
        FPV_NOISE_MIN_DISTANCE = builder.defineInRange("noise_min_distance", 20.0, 0.0, 1000.0)
        builder.comment("Maximum distance (blocks) where noise reaches full intensity for FPV drone")
        FPV_NOISE_MAX_DISTANCE = builder.defineInRange("noise_max_distance", 220.0, 0.0, 1000.0)
        builder.comment("Multiplier for noise intensity for FPV drone (0.0 - 2.0)")
        FPV_NOISE_INTENSITY_MULTIPLIER = builder.defineInRange("noise_intensity_multiplier", 1.0, 0.0, 2.0)
        builder.comment("Animation speed for noise effect for FPV drone (higher = faster)")
        FPV_NOISE_ANIMATION_SPEED = builder.defineInRange("noise_animation_speed", 40.0, 1.0, 500.0)
        builder.comment("Speed of noise pattern change for FPV drone (higher = faster pattern change, 0.1 - 10.0)")
        FPV_NOISE_CHANGE_SPEED = builder.defineInRange("noise_change_speed", 0.5, 0.1, 10.0)
        builder.comment("Scale of noise pattern for FPV drone (higher = finer grain, 0.5 - 5.0)")
        FPV_NOISE_SCALE = builder.defineInRange("noise_scale", 1.0, 0.5, 5.0)
        builder.comment("Tile size for noise texture for FPV drone (pixels)")
        FPV_NOISE_TILE_SIZE = builder.defineInRange("noise_tile_size", 64, 16, 256)
        builder.comment("Maximum distance (blocks) for FPV drone signal loss")
        FPV_MAX_DISTANCE = builder.defineInRange("max_distance", 250.0, 50.0, 500.0)
        builder.pop()

        builder.push("drone_signal")
        builder.comment("Last percent of max signal distance where analog noise becomes nearly opaque before signal loss")
        NOISE_BLACKOUT_DISTANCE_PERCENT = builder.defineInRange("blackout_distance_percent", 15.0, 0.0, 25.0)
        builder.comment("Enable straight-line signal attenuation from blocks between operator and drone")
        SIGNAL_OBSTRUCTIONS_ENABLED = builder.define("obstructions_enabled", true)
        builder.comment("How often controlled drones recalculate signal quality on the server, in ticks")
        SIGNAL_RECALC_INTERVAL_TICKS = builder.defineInRange("recalc_interval_ticks", 1, 1, 100)
        builder.comment("Multiplier for block obstruction losses in dB")
        SIGNAL_OBSTRUCTION_LOSS_MULTIPLIER = builder.defineInRange("obstruction_loss_multiplier", 1.0, 0.0, 10.0)
        builder.comment("Extra dB reserve before total signal loss; helps short obstructions degrade signal instead of killing it instantly")
        SIGNAL_LINK_MARGIN_DB = builder.defineInRange("link_margin_db", 4.0, 0.0, 40.0)
        builder.comment("dB span used to map remaining link budget into signal quality")
        SIGNAL_FADE_RANGE_DB = builder.defineInRange("fade_range_db", 20.0, 1.0, 80.0)
        builder.comment("How quickly displayed and server-side signal quality moves toward newly calculated values")
        SIGNAL_QUALITY_SMOOTHING = builder.defineInRange("quality_smoothing", 1.0, 0.0, 1.0)
        builder.comment("Radio frequency used for Fresnel-zone sampling, in MHz")
        SIGNAL_FREQUENCY_MHZ = builder.defineInRange("frequency_mhz", 2400.0, 300.0, 6000.0)
        builder.comment("Minimum number of Fresnel rays per signal calculation")
        SIGNAL_BASE_RAY_COUNT = builder.defineInRange("base_ray_count", 5, 1, 9)
        builder.comment("Hard cap for ray segments per signal calculation; detour paths use two segments each")
        SIGNAL_MAX_RAY_SEGMENTS = builder.defineInRange("max_ray_segments", 13, 1, 25)
        builder.comment("Enable cheap diffraction-style detour paths around heavy obstructions")
        SIGNAL_DIFFRACTION_ENABLED = builder.define("diffraction_enabled", true)
        builder.comment("Extra dB penalty applied to detour paths around obstructions")
        SIGNAL_DIFFRACTION_PENALTY_DB = builder.defineInRange("diffraction_penalty_db", 8.0, 0.0, 40.0)
        builder.comment("Minimum waypoint offset in blocks for detour paths around obstructions")
        SIGNAL_DIFFRACTION_OFFSET_BLOCKS = builder.defineInRange("diffraction_offset_blocks", 8.0, 1.0, 64.0)
        builder.pop()

        builder.push("mavic_drone")
        builder.comment("Maximum distance (blocks) for Mavic drone signal loss")
        MAVIC_MAX_DISTANCE = builder.defineInRange("max_distance", 200.0, 50.0, 500.0)
        builder.comment("Distance (blocks) where Mavic drone starts losing signal")
        MAVIC_SIGNAL_LOSS_DISTANCE = builder.defineInRange("signal_loss_distance", 150.0, 50.0, 500.0)
        builder.pop()

        builder.push("reb")
        builder.comment("Legacy large REB radius value kept for old configs; signal uses reb_cube_size")
        REB_RADIUS = builder.defineInRange("reb_radius", 100.0, 10.0, 500.0)
        builder.comment("Legacy mini REB radius value kept for old configs; signal uses reb_mini_cube_size")
        REB_MINI_RADIUS = builder.defineInRange("reb_mini_radius", 50.0, 5.0, 100.0)
        builder.comment("Full side length in blocks of the large REB full-block cubic interference zone")
        REB_CUBE_SIZE = builder.defineInRange("reb_cube_size", 50.0, 1.0, 500.0)
        builder.comment("Full side length in blocks of the mini REB full-block cubic interference zone")
        REB_MINI_CUBE_SIZE = builder.defineInRange("reb_mini_cube_size", 20.0, 1.0, 100.0)
        builder.comment("Full side length in blocks of the Warborn REB backpack full-block cubic interference zone")
        REB_BACKPACK_CUBE_SIZE = builder.defineInRange("reb_backpack_cube_size", 15.0, 1.0, 100.0)
        builder.comment("Maximum extra signal loss in dB applied by a large REB at point blank range")
        REB_SIGNAL_LOSS_DB = builder.defineInRange("reb_signal_loss_db", 25.0, 0.0, 120.0)
        builder.comment("Maximum extra signal loss in dB applied by a mini REB at point blank range")
        REB_MINI_SIGNAL_LOSS_DB = builder.defineInRange("reb_mini_signal_loss_db", 25.0, 0.0, 120.0)
        builder.comment("Maximum extra signal loss in dB applied by an active Warborn REB backpack inside its full-block cube")
        REB_BACKPACK_SIGNAL_LOSS_DB = builder.defineInRange("reb_backpack_signal_loss_db", 25.0, 0.0, 120.0)
        builder.pop()

        builder.push("shahed136")
        builder.comment("Maximum flight distance (blocks) for Shahed 136 from spawn point")
        SHAHED136_MAX_DISTANCE = builder.defineInRange("max_distance", 5000.0, 500.0, 30000.0)
        builder.comment("Explosion damage for Shahed 136")
        SHAHED136_EXPLOSION_DAMAGE = builder.defineInRange("explosion_damage", 300.0, 10.0, 1000.0)
        builder.comment("Explosion radius (blocks) for Shahed 136")
        SHAHED136_EXPLOSION_RADIUS = builder.defineInRange("explosion_radius", 15.0, 2.0, 30.0)
        builder.comment("Minimum speed (km/h) for Shahed 136 input validation")
        SHAHED136_MIN_SPEED_KMH = builder.defineInRange("min_speed_kmh", 150.0, 50.0, 500.0)
        builder.comment("Maximum speed (km/h) for Shahed 136 input validation")
        SHAHED136_MAX_SPEED_KMH = builder.defineInRange("max_speed_kmh", 200.0, 100.0, 1000.0)
        builder.comment("Minimum altitude (blocks) for Shahed 136 input validation")
        SHAHED136_MIN_ALTITUDE = builder.defineInRange("min_altitude", -100.0, -200.0, 320.0)
        builder.comment("Maximum altitude (blocks) for Shahed 136 input validation")
        SHAHED136_MAX_ALTITUDE = builder.defineInRange("max_altitude", 1000.0, 100.0, 5000.0)
        builder.comment("Default Cruise altitude (blocks above target) for Shahed 136")
        SHAHED136_CRUISE_ALTITUDE = builder.defineInRange("cruise_altitude", 80.0, -200.0, 5000.0)
        builder.pop()
    }
}
