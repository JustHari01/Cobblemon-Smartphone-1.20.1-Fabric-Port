package com.nbp.cobblemon_smartphone.util

import com.cobblemon.mod.common.api.pokemon.stats.Stats
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.pokemon.Pokemon
import com.nbp.cobblemon_smartphone.server.RotomResearchData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult

object RotomScannerHelper {

    /**
     * Finds the PokemonEntity currently targeted by the player's crosshair within [maxDist] blocks,
     * taking line-of-sight and bounding box intersections into account.
     */
    fun findTargetedPokemon(player: Player, maxDist: Double = 10.0): PokemonEntity? {
        val eyePos = player.getEyePosition(1.0f)
        val viewVec = player.getViewVector(1.0f)
        val endPos = eyePos.add(viewVec.scale(maxDist))
        val aabb = player.boundingBox.inflate(maxDist)
        val entities = player.level().getEntitiesOfClass(PokemonEntity::class.java, aabb) { it.isAlive }

        var closest: PokemonEntity? = null
        var closestDist = maxDist

        for (entity in entities) {
            val box = entity.boundingBox.inflate(0.35)
            val hit = box.clip(eyePos, endPos)
            if (hit.isPresent) {
                val dist = eyePos.distanceTo(hit.get())
                if (dist < closestDist) {
                    // Check if block obscures line of sight
                    val blockHit = player.level().clip(
                        ClipContext(
                            eyePos,
                            hit.get(),
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,
                            player
                        )
                    )
                    if (blockHit.type == HitResult.Type.MISS) {
                        closestDist = dist
                        closest = entity
                    }
                }
            }
        }
        return closest
    }

    /**
     * Checks if the given Pokémon is unregistered or has new Pokédex information for the player.
     */
    fun isUnregisteredOrNewFor(player: ServerPlayer, entity: PokemonEntity): Boolean =
        !RotomResearchData.get(player.server).hasSeen(
            player.uuid,
            entity.pokemon.species.resourceIdentifier.toString()
        )

    fun getEffectiveBattleTotal(pokemon: Pokemon): Int =
        Stats.PERMANENT.sumOf { stat -> pokemon.ivs.getOrDefault(stat) }
}
