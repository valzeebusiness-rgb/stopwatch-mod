package com.stopwatch;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class StopwatchMod implements ModInitializer {
	public static Block DISPLAY;
	public static Block BUTTON;
	public static BlockEntityType<DisplayBlockEntity> DISPLAY_ENTITY;

	@Override
	public void onInitialize() {
		DISPLAY = register("timer_display", TimerDisplayBlock::new);
		BUTTON = register("timer_button", TimerButtonBlock::new);
		DISPLAY_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("timer_display"),
				FabricBlockEntityTypeBuilder.create(DisplayBlockEntity::new, DISPLAY).build());
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(tab -> {
			tab.accept(DISPLAY);
			tab.accept(BUTTON);
		});
	}

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath("stopwatch", name);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				factory.apply(BlockBehaviour.Properties.of().setId(blockKey).strength(1.0f).noOcclusion()));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
	}
}
