package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Configuration;
import com.ilmusu.musuen.Resources;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModConfigurations
{
    public static class EnchantmentsConfig
    {
        public static final String ENABLED = "enabled";
        // These configurations were removed because they are defined by the data pack files of the enchantments
        public static final String OBSOLETE_RARITY = "rarity";
        public static final String OBSOLETE_MIN_LEVEL = "min_level";
        public static final String OBSOLETE_MAX_LEVEL = "max_level";
    }

    public static class ModConfig
    {
        public static final String DEMONIC_ENCHANTING_ENABLED = "demonic_enchanting_enabled";
        public static final String DEMONIC_ENCHANTING_BLOCKS = "demonic_enchanting_blocks";
        public static final String DEMONIC_DAMAGE_DEFAULT_CAMERA_TILT_DUMPER = "demonic_damage_default_camera_tilt_dumper";
        public static final String DEMONIC_DAMAGE_DEMONCTION_CAMERA_TILT_DUMPER = "demonic_damage_demonction_camera_tilt_dumper";
        public static final String VEIN_MINING_ENABLED_WHILE_SNEAKING = "vein_mining_enabled_while_sneaking";
        public static final String VEIN_MINING_ENABLED_WHILE_NOT_SNEAKING = "vein_mining_enabled_while_not_sneaking";
        public static final String VEIN_MINING_HAS_WHITE_LIST = "vein_mining_has_white_list";
        public static final String VEIN_MINING_WHITE_LIST = "vein_mining_white_list";
        // This configuration was removed because it can be changed with data packs
        public static final String OBSOLETE_VEIN_MINING_TOOLS = "vein_mining_tools";
        public static final String GLUTTONY_EFFICIENCY = "gluttony_efficiency";
    }

    public static final Configuration MOD = new Configuration(Resources.MOD_ID, "mod");
    public static final Configuration ENCHANTMENTS = new Configuration(Resources.MOD_ID, "enchantments");
    private static final Set<String> REGISTERED_ENCHANTMENTS = new HashSet<>();


    public static void load()
    {
        // Loading the existing mod configuration
        MOD.load();
        // Warning about the configurations that are now handled through data packs
        warnObsoleteConfig(MOD, ModConfig.OBSOLETE_VEIN_MINING_TOOLS, "use a data pack to change the item tag \"musuen:enchantable/vein_miner\"");
        // Creating the configuration for the mod
        MOD.setConfigIfAbsent(
            ModConfig.DEMONIC_ENCHANTING_ENABLED, true, """
            # The demonic enchanting is the mechanic that allows the enchanting table to take hearts from nearby
            # entities to provide demonic enchantments. Setting this flag as "false" disables this mechanic and
            # the demonic enchantments will be obtained thought the enchanting table as vanilla enchantments.""",
            Object::toString,
            Boolean::parseBoolean);
        MOD.setConfigIfAbsent(
            ModConfig.DEMONIC_ENCHANTING_BLOCKS,
            List.of(Identifier.of("minecraft:wither_skeleton_skull"), Identifier.of("minecraft:wither_skeleton_wall_skull")), """
            # These are the blocks that must be placed around the enchanting table to enable the demonic enchanting.
            # The blocks must be written inside the square brackets, separated by commas: the blocks ids can be
            # found in game using the F3+H "Advanced Tooltips". Remember to include both the floor and wall variants.
            # An example is the following: [minecraft:wither_skeleton_skull, minecraft:wither_skeleton_wall_skull]""",
            ModConfigurations::listOfIdentifiersToString,
            ModConfigurations::stringToListOfIdentifiers);
        MOD.setConfigIfAbsent(
            ModConfig.DEMONIC_DAMAGE_DEFAULT_CAMERA_TILT_DUMPER, 0.5F, """
            # When using Demonic Enchantments, the player is inflicted Demonic Damage and can be distracting because
            # the camera tilts with great amplitude and frequency. This value can be used to soften that effect.
            # Making this value smaller means that the camera tilt is dumped more.""",
            Object::toString,
            Float::parseFloat);
        MOD.setConfigIfAbsent(
            ModConfig.DEMONIC_DAMAGE_DEMONCTION_CAMERA_TILT_DUMPER, 0.8F, """
            # Same concept of the previous config. This value is used to soften the camera tilt even only when the user
            # is equipped with an armor having the Demonction Enchantment and the damage is Demonic Damage.
            # Making this value smaller means that the camera tilt is dumped more.""",
            Object::toString,
            Float::parseFloat);
        MOD.setConfigIfAbsent(
            ModConfig.VEIN_MINING_ENABLED_WHILE_SNEAKING, true, """
            # The union of this config flag and the next config flag define when the vein mining enchantment is
            # enabled. Setting this flag as "false" makes the vein mining work also when the player is sneaking.""",
            Object::toString,
            Boolean::parseBoolean);
        MOD.setConfigIfAbsent(
            ModConfig.VEIN_MINING_ENABLED_WHILE_NOT_SNEAKING, true, """
            # The union of this config flag and the previous config flag define when the vein mining enchantment is
            # enabled. Setting this flag as "false" makes the vein mining work also when the player is not sneaking.""",
            Object::toString,
            Boolean::parseBoolean);
        MOD.setConfigIfAbsent(
            ModConfig.VEIN_MINING_HAS_WHITE_LIST, false,"""
            # Normally, the vein mining enchantment digs any block that suited for the enchanted tool. Setting this
            # flag as "true" makes the dig logic work only on the white list of blocks defined on the next config.""",
            Object::toString,
            Boolean::parseBoolean);
        MOD.setConfigIfAbsent(
            ModConfig.VEIN_MINING_WHITE_LIST, List.of(), """
            # This is the white list of items that is allowed for the vein mining enchantment when the white list
            # is enabled. The blocks must be written inside the square brackets, separated by commas: the blocks ids
            # can be found in game using the F3+H "Advanced Tooltips".
            # An example is the following: [minecraft:stone, minecraft:dirt, minecraft:coal_ore]""",
            ModConfigurations::listOfIdentifiersToString,
            ModConfigurations::stringToListOfIdentifiers);
        MOD.setConfigIfAbsent(
            ModConfig.GLUTTONY_EFFICIENCY, 0.8F, """
            # The gluttony enchantment eats food only when the missing hunger is at least this fraction of the
            # hunger restored by the food, to avoid wasting too much food. Making this value smaller makes the
            # enchantment eat earlier (wasting more food), making it bigger makes it wait longer.
            # The value is clamped between 0.0 and 1.0.""",
            Object::toString,
            Float::parseFloat);

        // Loading the configuration for the enchantments from file
        ENCHANTMENTS.load();
    }

    public static boolean registerEnchantmentConfig(String name)
    {
        // Warning about the configurations that are now handled through data packs
        String dataPack = "the enchantment is now defined by the data pack file \"data/musuen/enchantment/"+name+".json\"";
        for(String obsolete : List.of(EnchantmentsConfig.OBSOLETE_RARITY, EnchantmentsConfig.OBSOLETE_MIN_LEVEL, EnchantmentsConfig.OBSOLETE_MAX_LEVEL))
            warnObsoleteConfig(ENCHANTMENTS, getEnchantmentConfigKey(name, obsolete), dataPack);

        // Creating the key in any case
        // Everything else (weight, anvil cost, levels, supported items) is defined by the data pack file of the enchantment
        String enabledKey = getEnchantmentConfigKey(name, EnchantmentsConfig.ENABLED);
        ENCHANTMENTS.setConfigIfAbsent(enabledKey, true, Object::toString, Boolean::parseBoolean);
        REGISTERED_ENCHANTMENTS.add(name);
        // Check if the enchantment is enabled
        return isEnchantmentEnabled(name);
    }

    public static void write()
    {
        MOD.writeConfigurationFile();
        ENCHANTMENTS.writeConfigurationFile();
    }

    public static boolean isDemonicEnchantingEnabled()
    {
        return (boolean) MOD.getConfigValue(ModConfig.DEMONIC_ENCHANTING_ENABLED, null);
    }

    @SuppressWarnings("unchecked")
    public static boolean isDemonicEnchantingBlock(BlockState state)
    {
        List<Identifier> blocks = (List<Identifier>) MOD.getConfigValue(ModConfig.DEMONIC_ENCHANTING_BLOCKS, null);
        return blocks.contains(Registries.BLOCK.getId(state.getBlock()));
    }

    public static float getDemonicDamageDefaultCameraDumping()
    {
        return (float) MOD.getConfigValue(ModConfig.DEMONIC_DAMAGE_DEFAULT_CAMERA_TILT_DUMPER, null);
    }

    public static float getDemonicDamageDemonctionCameraDumping()
    {
        return (float) MOD.getConfigValue(ModConfig.DEMONIC_DAMAGE_DEMONCTION_CAMERA_TILT_DUMPER, null);
    }

    public static float getGluttonyEfficiency()
    {
        float efficiency = (float) MOD.getConfigValue(ModConfig.GLUTTONY_EFFICIENCY, null);
        return MathHelper.clamp(efficiency, 0.0F, 1.0F);
    }

    public static boolean shouldEnableVeinMining(PlayerEntity player)
    {
        boolean isEnabledWhileSneaking = (boolean) MOD.getConfigValue(ModConfig.VEIN_MINING_ENABLED_WHILE_SNEAKING, null);
        boolean isEnabledWhileNotSneaking = (boolean) MOD.getConfigValue(ModConfig.VEIN_MINING_ENABLED_WHILE_NOT_SNEAKING, null);
        boolean isSneaking = player.isSneaking();
        return (isEnabledWhileSneaking && isSneaking) || (isEnabledWhileNotSneaking && !isSneaking);
    }

    public static boolean isVeinMiningEnchantmentWhiteListed()
    {
        return (boolean) MOD.getConfigValue(ModConfig.VEIN_MINING_HAS_WHITE_LIST, null);
    }

    @SuppressWarnings("unchecked")
    public static boolean isBlockVeinMiningWhiteListed(BlockState state)
    {
        if(!isVeinMiningEnchantmentWhiteListed())
            return true;

        List<Identifier> whiteList = (List<Identifier>) MOD.getConfigValue(ModConfig.VEIN_MINING_WHITE_LIST, null);
        return whiteList.contains(Registries.BLOCK.getId(state.getBlock()));
    }

    private static void warnObsoleteConfig(Configuration configuration, String key, String reason)
    {
        // The configuration is kept in the file so that the user does not lose its value
        if(configuration.hasConfig(key))
            Resources.LOGGER.warn("The configuration \""+key+"\" is not used anymore and has no effect: "+reason);
    }

    private static String getEnchantmentConfigKey(String enchantment, String config)
    {
        return enchantment+"."+config.toLowerCase();
    }

    public static boolean hasEnchantmentConfig(String enchantment)
    {
        return REGISTERED_ENCHANTMENTS.contains(enchantment);
    }

    public static boolean isEnchantmentEnabled(String enchantment)
    {
        if(!hasEnchantmentConfig(enchantment))
            return false;
        String enabledKey = getEnchantmentConfigKey(enchantment, EnchantmentsConfig.ENABLED);
        return (boolean) ENCHANTMENTS.getConfigValue(enabledKey, Boolean::parseBoolean);
    }

    @SuppressWarnings("unchecked")
    protected static String listOfIdentifiersToString(Object identifierList)
    {
        List<Identifier> identifiers = (List<Identifier>)identifierList;
        List<String> list = identifiers.stream().map(Identifier::toString).toList();
        return list.toString();
    }

    protected static List<Identifier> stringToListOfIdentifiers(String string)
    {
        string = string.trim();
        string = string.substring(1, string.length()-1);
        List<String> list = List.of(string.split(","));
        return list.stream().map((str) -> Identifier.of(str.strip())).toList();
    }
}
