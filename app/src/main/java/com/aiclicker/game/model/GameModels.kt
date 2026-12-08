package com.aiclicker.game.model

import kotlin.math.ceil
import kotlin.math.pow

enum class UpgradeEffectType {
    TAP_POWER,
    PASSIVE_DPS
}

data class UpgradeDefinition(
    val id: String,
    val name: String,
    val description: String,
    val baseCost: Double,
    val baseEffect: Double,
    val effectType: UpgradeEffectType,
    val costGrowthRate: Double = 1.15
) {
    fun costForLevel(currentLevel: Int): Double {
        return ceil(baseCost * costGrowthRate.pow(currentLevel))
    }
}

data class GameState(
    val eraTitle: String = "ЭРА 1: АЛГОРИТМЫ",
    val flops: Double = 0.0,
    val totalFlopsEarned: Double = 0.0,
    val totalTaps: Long = 0L,
    val upgradeLevels: Map<String, Int> = emptyMap()
) {
    val flopsPerTap: Double
        get() {
            val bonus = Era1Catalog.upgrades
                .filter { it.effectType == UpgradeEffectType.TAP_POWER }
                .sumOf { (upgradeLevels[it.id] ?: 0) * it.baseEffect }
            return 1.0 + bonus
        }

    val flopsPerSecond: Double
        get() = Era1Catalog.upgrades
            .filter { it.effectType == UpgradeEffectType.PASSIVE_DPS }
            .sumOf { (upgradeLevels[it.id] ?: 0) * it.baseEffect }

    val totalUpgradeLevels: Int
        get() = upgradeLevels.values.sum()
}

object Era1Catalog {
    val upgrades: List<UpgradeDefinition> = listOf(
        UpgradeDefinition(
            id = "if_else",
            name = "if-else костыль",
            description = "Усиливает ручной тап: +1 FLOPS за нажатие",
            baseCost = 15.0,
            baseEffect = 1.0,
            effectType = UpgradeEffectType.TAP_POWER
        ),
        UpgradeDefinition(
            id = "bubble_sort",
            name = "Сортировка пузырьком",
            description = "Медленно, но работает в фоне",
            baseCost = 25.0,
            baseEffect = 0.5,
            effectType = UpgradeEffectType.PASSIVE_DPS
        ),
        UpgradeDefinition(
            id = "regex_engine",
            name = "Регулярные выражения",
            description = "Парсит сырые данные со скоростью магии",
            baseCost = 120.0,
            baseEffect = 3.0,
            effectType = UpgradeEffectType.PASSIVE_DPS
        ),
        UpgradeDefinition(
            id = "graph_search",
            name = "Алгоритмы на графах",
            description = "BFS, DFS и Дейкстра ищут кратчайший путь",
            baseCost = 550.0,
            baseEffect = 14.0,
            effectType = UpgradeEffectType.PASSIVE_DPS
        ),
        UpgradeDefinition(
            id = "old_laptop",
            name = "Старый ноутбук",
            description = "Шумит как турбина, но стабильно считает FLOPS",
            baseCost = 2400.0,
            baseEffect = 60.0,
            effectType = UpgradeEffectType.PASSIVE_DPS
        )
    )
}
