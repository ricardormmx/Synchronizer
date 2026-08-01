package dev.ricardorm.synchronizer.objects;

import java.util.HashMap;

public record PlayerStatsDto(
        HashMap<String, Integer> stats
) {}
