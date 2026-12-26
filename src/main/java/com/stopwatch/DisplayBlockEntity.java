package com.stopwatch;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

// The numbers are a vanilla text_display entity placed just in front of the black screen.
public class DisplayBlockEntity extends BlockEntity {
	private static final float SCALE = 2.6f;
	private long ticks;
	private boolean running;
	private boolean spawned;

	public DisplayBlockEntity(BlockPos pos, BlockState state) {
		super(StopwatchMod.DISPLAY_ENTITY, pos, state);
	}

	public void toggle() {
		running = !running;
		setChanged();
	}

	public void reset() {
		running = false;
		ticks = 0;
		spawned = false;
		setChanged();
	}

	public static void tick(Level level, BlockPos pos, BlockState state, DisplayBlockEntity timer) {
		ServerLevel server = (ServerLevel) level;
		if (!timer.spawned) {
			timer.spawn(server, pos, state.getValue(TimerDisplayBlock.FACING));
			timer.spawned = true;
			timer.setChanged();
		}
		if (timer.running) {
			timer.ticks++;
			timer.setChanged();
			run(server, "data merge entity " + selector(pos) + " {text:" + timer.text() + "}");
		}
	}

	private String text() {
		long cs = ticks * 5;
		String time = String.format(Locale.ROOT, "%02d:%02d:%02d", cs / 6000, cs / 100 % 60, cs % 100);
		return "{text:\"" + time + "\",color:\"#55FF7F\"}";
	}

	private void spawn(ServerLevel level, BlockPos pos, Direction facing) {
		removeText(level, pos);
		double x = pos.getX() + 0.5 - facing.getStepX() * 0.24;
		double z = pos.getZ() + 0.5 - facing.getStepZ() * 0.24;
		run(level, String.format(Locale.ROOT,
				"summon minecraft:text_display %f %f %f {Tags:[\"%s\"],text:%s,background:0,Rotation:[%ff,0f],"
				+ "brightness:{sky:15,block:15},transformation:{translation:[0f,0f,0f],scale:[%ff,%ff,%ff],"
				+ "left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}",
				x, pos.getY() + 0.2, z, tag(pos), text(), facing.toYRot(), SCALE, SCALE, SCALE));
	}

	public static void removeText(ServerLevel level, BlockPos pos) {
		run(level, "kill " + selector(pos));
	}

	private static String tag(BlockPos pos) {
		return "stopwatch_" + pos.asLong();
	}

	private static String selector(BlockPos pos) {
		return "@e[type=minecraft:text_display,tag=" + tag(pos) + ",x=" + pos.getX() + ",y=" + pos.getY()
				+ ",z=" + pos.getZ() + ",distance=..3,limit=1]";
	}

	private static void run(ServerLevel level, String command) {
		level.getServer().getCommands().performPrefixedCommand(
				level.getServer().createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("ticks", ticks);
		output.putBoolean("running", running);
		output.putBoolean("spawned", spawned);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ticks = input.getLongOr("ticks", 0L);
		running = input.getBooleanOr("running", false);
		spawned = input.getBooleanOr("spawned", false);
	}
}
