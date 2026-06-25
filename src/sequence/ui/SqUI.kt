package sequence.ui

import arc.Events
import mindustry.game.EventType.ClientLoadEvent
import sequence.SeqMod

object SqUI {
    fun load() {
        Events.on(ClientLoadEvent::class.java) {
            if (!SeqMod.dev) return@on
        }
    }
}
