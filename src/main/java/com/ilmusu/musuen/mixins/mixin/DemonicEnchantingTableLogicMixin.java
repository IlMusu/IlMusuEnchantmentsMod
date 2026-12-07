package com.ilmusu.musuen.mixins.mixin;

import com.google.common.collect.Lists;
import com.ilmusu.musuen.client.particles.colored_enchant.ColoredGlyphParticleEffect;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.MixinSharedData;
import com.ilmusu.musuen.mixins.interfaces._IDemonicEnchantmentScreenHandler;
import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.ilmusu.musuen.registries.ModCriteria;
import com.ilmusu.musuen.registries.ModEnchantmentTags;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public abstract class DemonicEnchantingTableLogicMixin
{
    @Mixin(EnchantmentScreenHandler.class)
    public abstract static class DemonicEnchantmentScreenHandler implements _IDemonicEnchantmentScreenHandler
    {
        @Shadow @Final private ScreenHandlerContext context;
        @Shadow @Final public int[] enchantmentId;

        @Unique private static final int DEMONIC_ENCHANTING_ENTITY_RADIUS = 7;
        @Unique private final int[] demonicEnchantments = new int[3];

        @Override
        public boolean hasDemonicEnchantment(int slot)
        {
            return demonicEnchantments[slot] == 1;
        }

        @Inject(method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/screen/ScreenHandlerContext;)V", at = @At("TAIL"))
        private void addDemonicEnchantmentProperty(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context, CallbackInfo ci)
        {
            // Adding properties to the screen handler so that this data is synced between client and server
            AccessorScreenHandler self = (AccessorScreenHandler)this;
            self.addPropertyAccess(Property.create(this.demonicEnchantments, 0));
            self.addPropertyAccess(Property.create(this.demonicEnchantments, 1));
            self.addPropertyAccess(Property.create(this.demonicEnchantments, 2));
        }

        @Inject(method = "method_17411", at = @At(value = "HEAD"))
        private void checkSkullsAroundEnchantingTable(ItemStack itemStack, World world, BlockPos pos, CallbackInfo ci)
        {
            // Checking if there are all the skulls around
            MixinSharedData.skullsAroundEnchantingTable = 0;

            // Count the number of skulls around the enchanting table
            for(BlockPos offset : _IDemonicEnchantmentScreenHandler.SKULLS_OFFSETS)
                if(_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(pos.add(offset))))
                    ++MixinSharedData.skullsAroundEnchantingTable;
        }

        @Inject(method = "generateEnchantments", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/enchantment/EnchantmentHelper;generateEnchantments(Lnet/minecraft/util/math/random/Random;Lnet/minecraft/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"
        ))
        private void storeGeneratingFromEnchantingTableFlag(DynamicRegistryManager registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir)
        {
            MixinSharedData.isGeneratingFromEnchantingTable = true;
            MixinSharedData.enchantingTableRegistries = registries;
        }

        @Inject(method = "generateEnchantments", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/enchantment/EnchantmentHelper;generateEnchantments(Lnet/minecraft/util/math/random/Random;Lnet/minecraft/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;",
                shift = At.Shift.AFTER
        ))
        private void removeGeneratingFromEnchantingTableFlag(DynamicRegistryManager registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir)
        {
            MixinSharedData.isGeneratingFromEnchantingTable = false;
            MixinSharedData.enchantingTableRegistries = null;
        }

        @Inject(method = "method_17411", at = @At(
                value = "INVOKE",
                target = "Ljava/util/List;isEmpty()Z"
        ))
        private void modifyEnchantmentListForSlotDisplay(ItemStack itemStack, World world, BlockPos pos, CallbackInfo ci,
                                                         @Local(ordinal = 1) int j, @Local List<EnchantmentLevelEntry> list)
        {
            // Demonic enchanting should be enabled
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            // It is possibile that no enchantments are generated for a level
            if(list.isEmpty())
            {
                this.demonicEnchantments[j] = 0;
                return;
            }

            // This is a fix which prevents using the @Redirect
            EnchantmentLevelEntry entry = list.get(0);
            if(ModEnchantmentHelper.isDemonic(entry.enchantment))
            {
                // Marking that the enchantment in that slot is demonic
                this.demonicEnchantments[j] = 1;
                // Leaving only that demonic enchantment so that it will be the one displayed
                list.clear();
                list.add(entry);
            }
            else
            {
                // Resetting the flag if there is not a demonic enchantment
                this.demonicEnchantments[j] = 0;
            }
        }

        @Inject(method = "onButtonClick", cancellable = true, at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/screen/ScreenHandlerContext;run(Ljava/util/function/BiConsumer;)V"
        ))
        private void takeHealthFromNearbyEntities(PlayerEntity player, int id, CallbackInfoReturnable<Boolean> cir)
        {
            // Demonic enchanting should be enabled
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            this.context.run((world, pos) ->
            {
                RegistryEntry<Enchantment> enchantment = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
                    .getIndexedEntries().get(this.enchantmentId[id]);
                if(enchantment == null || !ModEnchantmentHelper.isDemonic(enchantment))
                    return;

                float healthToConsume = (id == 0 ? 10 : id == 1 ? 20 : 40) * 2;
                Box box = new Box(pos.up()).expand(DEMONIC_ENCHANTING_ENTITY_RADIUS, 2, DEMONIC_ENCHANTING_ENTITY_RADIUS);

                // Consuming the health of non player entities
                List<LivingEntity> nearEntities = world.getNonSpectatingEntities(LivingEntity.class, box);
                nearEntities.removeIf((entity) -> entity instanceof PlayerEntity);
                healthToConsume = takeHealthFromEntitiesRandomly(world, nearEntities, healthToConsume);

                // Check before taking the life of players
                if(healthToConsume <= 0)
                {
                    ModCriteria.DEMONIC_ENCHANTMENT.trigger((ServerPlayerEntity)player, enchantment);
                    return;
                }

                // Consuming the health of player entities
                List<PlayerEntity> players = world.getNonSpectatingEntities(PlayerEntity.class, box);
                players.removeIf(PlayerEntity::isCreative);
                healthToConsume = takeHealthFromEntitiesRandomly(world, players, healthToConsume);

                // Check after taking the life of players
                if(healthToConsume <= 0 || player.isCreative())
                {
                    ModCriteria.DEMONIC_ENCHANTMENT.trigger((ServerPlayerEntity)player, enchantment);
                    return;
                }

                cir.setReturnValue(false);

            });
        }

        @Unique
        private static float takeHealthFromEntitiesRandomly(World world, List<? extends LivingEntity> entities, float healthToConsume)
        {
            while(healthToConsume > 0 && !entities.isEmpty())
            {
                int index = world.getRandom().nextInt(entities.size());
                LivingEntity entity = entities.get(index);
                // Computing the health do remove
                float damage = Math.min(entity.getHealth(), healthToConsume);
                // Prevent non-attackable entities from blocking loop
                DamageSource source = ((_IModDamageSources)world.getDamageSources()).demonicEnchanting();
                if(!entity.damage(source, damage) || entity.isDead())
                    entities.remove(index);
                // Removing the health and check for death
                // Updating the remaining health to consume
                healthToConsume -= damage;
            }

            return healthToConsume;
        }
    }


    @Mixin(EnchantmentHelper.class)
    public abstract static class FixEnchantmentGenerationList
    {
        @Unique private static int enchantingPower = 0;

        @Inject(method = "generateEnchantments", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/enchantment/EnchantmentHelper;getPossibleEntries(ILnet/minecraft/item/ItemStack;Ljava/util/stream/Stream;)Ljava/util/List;"
        ))
        private static void storeEnchantingPower(Random random, ItemStack stack, int level, Stream<RegistryEntry<Enchantment>> possibleEnchantments,
                                                 CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir)
        {
            // Storing the modified power level
            FixEnchantmentGenerationList.enchantingPower = level;
        }

        @ModifyReturnValue(method = "generateEnchantments", at = @At("RETURN"))
        private static List<EnchantmentLevelEntry> fixEnchantmentListWithDemonicEnchantments(List<EnchantmentLevelEntry> list,
            Random random, ItemStack stack, int level, Stream<RegistryEntry<Enchantment>> possibleEnchantments)
        {
            // Getting and resetting the modified power level
            int power = FixEnchantmentGenerationList.enchantingPower;
            FixEnchantmentGenerationList.enchantingPower = 0;

            // Demonic enchanting should be enabled for demonic enchantments to be added manually
            if(!ModConfigurations.isDemonicEnchantingEnabled() || power <= 0)
                return list;

            // Check if a demonic enchantment can be added to the list
            DynamicRegistryManager registries = MixinSharedData.enchantingTableRegistries;
            if(!MixinSharedData.isGeneratingFromEnchantingTable || registries == null || MixinSharedData.skullsAroundEnchantingTable < 3)
                return list;

            // There is a 1/10 chance of extracting a demonic enchantment
            float extracted = random.nextFloat();
            float additional = (MixinSharedData.skullsAroundEnchantingTable-3)*0.05F;
            if(extracted > 0.10F+additional)
                return list;

            // Adding only one demonic enchantment at the beginning of the list
            List<EnchantmentLevelEntry> demonics = getPossibleDemonicEntries(registries, power, stack, list);
            Weighting.getRandom(random, demonics).ifPresent((entry -> list.add(0, entry)));
            return list;
        }

        // Copied and modified from the EnchantmentHelper
        @Unique
        private static List<EnchantmentLevelEntry> getPossibleDemonicEntries(DynamicRegistryManager registries, int power, ItemStack stack, List<EnchantmentLevelEntry> generated)
        {
            ArrayList<EnchantmentLevelEntry> list = Lists.newArrayList();
            boolean isBook = stack.isOf(Items.BOOK);

            Optional<RegistryEntryList.Named<Enchantment>> demonics = registries.get(RegistryKeys.ENCHANTMENT).getEntryList(ModEnchantmentTags.DEMONIC);
            if(demonics.isEmpty())
                return list;

            block0: for (RegistryEntry<Enchantment> demonic : demonics.get())
            {
                Enchantment enchantment = demonic.value();
                // The target must be acceptable or a book
                if(!enchantment.isPrimaryItem(stack) && !isBook)
                    continue;
                // The demonic enchantment must be compatible with the already generated enchantments
                if(generated.stream().anyMatch((entry -> !Enchantment.canBeCombined(entry.enchantment, demonic))))
                    continue;

                for (int i = enchantment.getMaxLevel(); i >= enchantment.getMinLevel(); --i)
                {
                    // Adding the enchantment at the max possible level given the power
                    if (power < enchantment.getMinPower(i) || power > enchantment.getMaxPower(i))
                        continue;

                    list.add(new EnchantmentLevelEntry(demonic, i));
                    continue block0;
                }
            }
            return list;
        }
    }

    @Mixin(EnchantingTableBlock.class)
    public abstract static class ChangeEnchantingTableBehavior
    {
        @Inject(method = "canAccessPowerProvider", at = @At("HEAD"), cancellable = true)
        private static void fixBookshelvesAccessWithSkulls(World world, BlockPos tablePos, BlockPos bookshelfOffset, CallbackInfoReturnable<Boolean> cir)
        {
            // This is a fix which prevents using the @Redirect
            BlockPos vanillaAirPos = tablePos.add(bookshelfOffset.getX()/2, bookshelfOffset.getY(), bookshelfOffset.getZ()/2);
            if(_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(vanillaAirPos)))
                cir.setReturnValue(world.getBlockState(tablePos.add(bookshelfOffset)).isOf(Blocks.BOOKSHELF));
        }

        @Inject(method = "randomDisplayTick", at = @At("TAIL"))
        private void addDemonicEnchantingGlyphParticles(BlockState state, World world, BlockPos pos, Random random, CallbackInfo ci)
        {
            // Demonic enchanting should be enabled for particles to spawn
            if(!ModConfigurations.isDemonicEnchantingEnabled())
                return;

            for(BlockPos offset : _IDemonicEnchantmentScreenHandler.SKULLS_OFFSETS)
            {
                if(random.nextInt(8) != 0 || !_IDemonicEnchantmentScreenHandler.isDemonicEnchantingBlock(world.getBlockState(pos.add(offset))))
                    continue;

                Vec3d pos0 = new Vec3d(pos.getX() + 0.5, (double)pos.getY() + 2.0, (double)pos.getZ() + 0.5);
                Vec3d vel = new Vec3d(offset.getX()+random.nextFloat()-0.5, offset.getY()-random.nextFloat()-1.0, offset.getZ()+random.nextFloat()-0.5);
                ParticleEffect effect = new ColoredGlyphParticleEffect(new Color(107, 15, 15));
                world.addParticle(effect, pos0.x, pos0.y, pos0.z, vel.x, vel.y, vel.z);
            }
        }
    }
}