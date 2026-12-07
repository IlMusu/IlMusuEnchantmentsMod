package com.ilmusu.musuen.mixins.interfaces;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

public interface _IPlayerPockets
{
    Container getPockets();

    int getPocketLevel();

    void setPocketsOpen(boolean open);

    boolean arePocketsOpen();

    void clone(_IPlayerPockets other);

    void updatePocketsLevel(Level world, int pocketsLevel);

    void updatePocketSlot(PocketSlot slot);

    class PocketSlot extends Slot
    {
        public boolean enabled = false;
        public boolean isRecipeBookOpen = false;
        public boolean arePocketsOpen = false;

        public PocketSlot(Container inventory, int index, int x, int y)
        {
            super(inventory, index, x, y);
        }

        @Override
        public boolean isActive()
        {
            return !this.isRecipeBookOpen && this.arePocketsOpen && this.enabled;
        }
    }
}