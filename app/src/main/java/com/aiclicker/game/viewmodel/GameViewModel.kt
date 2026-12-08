package com.aiclicker.game.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiclicker.game.model.Era1Catalog
import com.aiclicker.game.model.GameState
import com.aiclicker.game.model.UpgradeDefinition
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    init {
        startGameLoop()
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            val tickMillis = 100L
            val tickFraction = tickMillis / 1000.0
            while (isActive) {
                delay(tickMillis)
                _state.update { current ->
                    val gain = current.flopsPerSecond * tickFraction
                    if (gain > 0.0) {
                        current.copy(
                            flops = current.flops + gain,
                            totalFlopsEarned = current.totalFlopsEarned + gain
                        )
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun onCoreTap() {
        _state.update { current ->
            val tapGain = current.flopsPerTap
            current.copy(
                flops = current.flops + tapGain,
                totalFlopsEarned = current.totalFlopsEarned + tapGain,
                totalTaps = current.totalTaps + 1
            )
        }
    }

    fun buyUpgrade(upgrade: UpgradeDefinition) {
        _state.update { current ->
            val currentLevel = current.upgradeLevels[upgrade.id] ?: 0
            val cost = upgrade.costForLevel(currentLevel)
            if (current.flops < cost) {
                return@update current
            }
            val updatedLevels = current.upgradeLevels.toMutableMap().apply {
                put(upgrade.id, currentLevel + 1)
            }
            current.copy(
                flops = (current.flops - cost).coerceAtLeast(0.0),
                upgradeLevels = updatedLevels
            )
        }
    }

    fun getUpgrades(): List<UpgradeDefinition> = Era1Catalog.upgrades
}
