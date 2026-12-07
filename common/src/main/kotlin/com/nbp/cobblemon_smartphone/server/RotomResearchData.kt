package com.nbp.cobblemon_smartphone.server

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.server.MinecraftServer
import net.minecraft.world.level.saveddata.SavedData
import java.util.UUID

/** Persistent species notes used by the phone scanner on Cobblemon versions without a Pokédex API. */
class RotomResearchData : SavedData() {
    private val seenByPlayer = mutableMapOf<UUID, MutableSet<String>>()
    private val ownedByPlayer = mutableMapOf<UUID, MutableSet<String>>()

    fun hasSeen(player: UUID, speciesId: String): Boolean = speciesId in seenByPlayer[player].orEmpty()

    fun speciesSeenBy(player: UUID): Set<String> = seenByPlayer[player]?.toSet() ?: emptySet()

    fun countSeen(player: UUID): Int = seenByPlayer[player]?.size ?: 0

    fun countOwned(player: UUID): Int = ownedByPlayer[player]?.size ?: 0

    fun markSeen(player: UUID, speciesId: String, owned: Boolean = false): Boolean {
        if (speciesId.isBlank()) return false
        val added = seenByPlayer.getOrPut(player) { mutableSetOf() }.add(speciesId)
        val ownedAdded = owned && ownedByPlayer.getOrPut(player) { mutableSetOf() }.add(speciesId)
        if (added || ownedAdded) setDirty()
        return added
    }

    fun shareFirstMissing(donor: UUID, recipient: UUID): String? {
        val recipientSeen = seenByPlayer[recipient].orEmpty()
        val discovered = seenByPlayer[donor].orEmpty().firstOrNull { it !in recipientSeen } ?: return null
        markSeen(recipient, discovered)
        return discovered
    }

    override fun save(tag: CompoundTag): CompoundTag {
        tag.put(SEEN_KEY, encodePlayers(seenByPlayer))
        tag.put(OWNED_KEY, encodePlayers(ownedByPlayer))
        return tag
    }

    private fun encodePlayers(source: Map<UUID, Set<String>>): CompoundTag {
        val result = CompoundTag()
        for ((player, species) in source) {
            val list = ListTag()
            species.sorted().forEach { list.add(StringTag.valueOf(it)) }
            result.put(player.toString(), list)
        }
        return result
    }

    companion object {
        private const val NAME = "cobblemon_smartphone_rotom_research"
        private const val SEEN_KEY = "seen"
        private const val OWNED_KEY = "owned"

        fun get(server: MinecraftServer): RotomResearchData =
            server.overworld().dataStorage.computeIfAbsent(
                { tag -> load(tag) },
                { RotomResearchData() },
                NAME
            )

        private fun load(tag: CompoundTag): RotomResearchData {
            val data = RotomResearchData()
            decodePlayers(tag.getCompound(SEEN_KEY), data.seenByPlayer)
            decodePlayers(tag.getCompound(OWNED_KEY), data.ownedByPlayer)
            return data
        }

        private fun decodePlayers(source: CompoundTag, target: MutableMap<UUID, MutableSet<String>>) {
            for (key in source.allKeys) {
                val player = runCatching { UUID.fromString(key) }.getOrNull() ?: continue
                val list = source.getList(key, Tag.TAG_STRING.toInt())
                val species = mutableSetOf<String>()
                for (index in 0 until list.size) {
                    list.getString(index).takeIf { it.isNotBlank() }?.let(species::add)
                }
                if (species.isNotEmpty()) target[player] = species
            }
        }

    }
}
