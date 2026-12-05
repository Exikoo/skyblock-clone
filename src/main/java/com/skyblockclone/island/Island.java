package com.skyblockclone.island;

import java.util.UUID;

/**
 * One player's island plot: the owner plus the grid cell the island sits in.
 *
 * @param owner the player who owns this island
 * @param cellX grid cell column (island occupies the square [cellX * spacing, (cellX + 1) * spacing))
 * @param cellZ grid cell row
 */
public record Island(UUID owner, int cellX, int cellZ) {
}
