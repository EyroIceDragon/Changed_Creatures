
package net.hhdsj.changed_creatures.item.materials;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class SulphurItem extends Item {
	public SulphurItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.RARE));
	}
}
