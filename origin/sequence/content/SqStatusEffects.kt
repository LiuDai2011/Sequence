package sequence.content

import arc.func.Cons
import arc.func.Cons2
import arc.util.Time
import mindustry.entities.units.StatusEntry
import mindustry.gen.Unit
import mindustry.type.StatusEffect
import sequence.core.SeqElem
import sequence.graphic.SqColor
import sequence.util.MUnit
import sequence.util.clearImmunities
import sequence.util.invoke
import sequence.util.register
import kotlin.math.pow

object SqStatusEffects {
    lateinit var brokenShield: SqStatusEffect
    lateinit var corrode: SqStatusEffect
    lateinit var curse: SqStatusEffect
    lateinit var entropyIncreasing: SqStatusEffect
    lateinit var repair: SqStatusEffect

    fun load() {
        brokenShield = SqStatusEffect("broken-shield").register {
            color = SqColor.brokenShield
            damage = 2.7f / 60f
            onUpdate = Cons2 { unit, _ ->
                unit.shield = (unit.shield - (damage * 60f).pow(4) * Time.delta).coerceAtLeast(0f)
            }
        }
        corrode = SqStatusEffect("corrode").register {
            color = SqColor.corrode
            damage = 55f / 60f
            speedMultiplier = 0.5f
            healthMultiplier = 0.9f
            reloadMultiplier = 0.8f
            buildSpeedMultiplier = 0.8f
            damageMultiplier = 0.9f
            effect = SqFx.corrode
        }
        curse = SqStatusEffect("curse").register {
            color = SqColor.curse
            damage = 75f / 60f
            speedMultiplier = 0.46f
            healthMultiplier = 0.85f
            reloadMultiplier = 0.86f
            effect = SqFx.curse
        }
        entropyIncreasing = SqStatusEffect("entropy-increasing").register {
            clearImmunities()
            color = SqColor.entropyIncreasing
            damage = 288f / 60f
            effectChance = 1f
            effect = SqFx.entropyIncreasing
            onUpdate = Cons2 { unit, _ ->
                unit.shield *= 0.995f.pow(Time.delta)
                unit.health = unit.health.coerceAtMost(unit.maxHealth)
            }
        }
        repair = SqStatusEffect("repair").register {
            color = SqColor.repair
            damage = -45f / 60f
        }
    }

    class SqStatusEffect(name: String) : StatusEffect(name), SeqElem {
        var ord: Int = -1
        override val order: Int
            get() = ord
        var onUpdate: Cons2<MUnit, StatusEntry> = Cons2 { _, _ -> }

        override fun update(unit: Unit?, entry: StatusEntry?) {
            super.update(unit, entry)
            unit ?: return
            entry ?: return
            onUpdate(unit, entry)
        }
    }
}