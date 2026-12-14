package com.l2jfree.gameserver.geodata;

import java.io.File;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.l2jfree.Config;
import com.l2jfree.gameserver.model.world.L2World;

/**
 * Measurement branch only, not for main. Times the reads of the geodata engine on the synthetic region of
 * tools/measure/geodata.py, kind of block by kind of block. It does nothing unless L2JFREE_BENCH_ROOT names the folder
 * that holds data/geodata, so an ordinary build is not slowed.
 */
class GeoBenchMeasure
{
	private static final int REGION_X = 17;
	private static final int REGION_Y = 25;
	private static final int GROUND = -3104;
	private static final int POINTS = 8192;
	private static final int WARMUP_ROUNDS = 6;
	private static final int ROUNDS = 11;
	private static final int OPS_PER_ROUND = 400_000;

	private static long sink;

	private interface Op
	{
		long run(GeoEngine geo, int[] p, int i);
	}

	@Test
	void measure()
	{
		final String root = System.getenv("L2JFREE_BENCH_ROOT");
		if (root == null)
			return;

		Config.DATAPACK_ROOT = new File(root);
		Config.GEODATA = 1;
		Config.FORCE_GEODATA = true;
		final GeoEngine geo = GeoEngine.getInstance();

		final String[] kinds = { "flat", "complex", "multilevel", "mix" };
		for (String kind : kinds)
		{
			final int[] p = points(kind);
			run("getHeight", kind, geo, p, (g, a, i) -> g.getHeight(a[i * 6], a[i * 6 + 1], a[i * 6 + 2]));
			run("getNSWE", kind, geo, p, (g, a, i) -> g.getNSWE(a[i * 6], a[i * 6 + 1], a[i * 6 + 2], 0));
			run("canSeeTarget", kind, geo, p,
					(g, a, i) -> g.canSeeTarget(a[i * 6], a[i * 6 + 1], a[i * 6 + 2], a[i * 6 + 3], a[i * 6 + 4], a[i * 6 + 5], 0) ? 1 : 0);
			run("moveCheck", kind, geo, p, (g, a, i) -> {
				final com.l2jfree.gameserver.model.Location l = g.moveCheck(a[i * 6], a[i * 6 + 1], a[i * 6 + 2], a[i * 6 + 3],
						a[i * 6 + 4], a[i * 6 + 5], 0);
				return l.getX() + l.getY() + l.getZ();
			});
		}
		System.out.println("BENCH sink " + sink);
	}

	/** Six ints a point: x, y, z, then a target a few cells away. Every point lies in the stripe of its kind of block. */
	private static int[] points(String kind)
	{
		final Random random = new Random(42L);
		final int[] out = new int[POINTS * 6];
		final int geoX0 = (REGION_X - 10) << 11;
		final int geoY0 = (REGION_Y - 10) << 11;
		for (int i = 0; i < POINTS; i++)
		{
			int blockY;
			final String pick = kind.equals("mix") ? new String[] { "flat", "complex", "multilevel" }[random.nextInt(3)] : kind;
			switch (pick)
			{
				case "multilevel":
					blockY = 16 * random.nextInt(16);
					break;
				case "complex":
					blockY = 4 * random.nextInt(64) + 1;
					break;
				default:
					do
						blockY = 1 + random.nextInt(254);
					while (blockY % 4 == 1 || blockY % 16 == 0);
			}
			final int geoX = geoX0 + 16 + random.nextInt(2048 - 32);
			final int geoY = geoY0 + (blockY << 3) + random.nextInt(8);
			final int tx = geoX + random.nextInt(13) - 6;
			final int ty = geoY + random.nextInt(13) - 6;
			out[i * 6] = (geoX << 4) + L2World.MAP_MIN_X + 8;
			out[i * 6 + 1] = (geoY << 4) + L2World.MAP_MIN_Y + 8;
			out[i * 6 + 2] = GROUND;
			out[i * 6 + 3] = (tx << 4) + L2World.MAP_MIN_X + 8;
			out[i * 6 + 4] = (ty << 4) + L2World.MAP_MIN_Y + 8;
			out[i * 6 + 5] = GROUND;
		}
		return out;
	}

	private static void run(String name, String kind, GeoEngine geo, int[] points, Op op)
	{
		final double[] perOp = new double[ROUNDS];
		for (int round = -WARMUP_ROUNDS; round < ROUNDS; round++)
		{
			long acc = 0L;
			final long begin = System.nanoTime();
			for (int n = 0; n < OPS_PER_ROUND; n++)
				acc += op.run(geo, points, n % POINTS);
			final long spent = System.nanoTime() - begin;
			sink += acc;
			if (round >= 0)
				perOp[round] = (double)spent / OPS_PER_ROUND;
		}
		Arrays.sort(perOp);
		record(String.format("BENCH %s %s min_ns=%.1f median_ns=%.1f max_ns=%.1f%n", name, kind, perOp[0], perOp[ROUNDS / 2],
				perOp[ROUNDS - 1]));
	}

	private static void record(String line)
	{
		System.out.print(line);
		final String out = System.getenv("L2JFREE_BENCH_OUT");
		if (out != null)
		{
			try
			{
				java.nio.file.Files.writeString(java.nio.file.Path.of(out), line,
					java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
			}
			catch (java.io.IOException e)
			{
				throw new IllegalStateException(e);
			}
		}
	}
}
