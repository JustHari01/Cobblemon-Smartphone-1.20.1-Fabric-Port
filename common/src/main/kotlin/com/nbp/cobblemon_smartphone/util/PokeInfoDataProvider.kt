package com.nbp.cobblemon_smartphone.util

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.api.pokemon.evolution.Evolution
import com.cobblemon.mod.common.api.pokemon.stats.Stats
import com.cobblemon.mod.common.pokemon.Species
import com.cobblemon.mod.common.pokemon.FormData
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility
import com.cobblemon.mod.common.pokemon.evolution.variants.ItemInteractionEvolution
import com.cobblemon.mod.common.pokemon.evolution.variants.LevelUpEvolution
import com.cobblemon.mod.common.pokemon.evolution.variants.TradeEvolution
import com.cobblemon.mod.common.pokemon.evolution.variants.BlockClickEvolution
import com.cobblemon.mod.common.api.spawning.CobblemonSpawnPools
import com.cobblemon.mod.common.api.spawning.TimeRange
import com.cobblemon.mod.common.api.spawning.condition.SpawningCondition
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail
import com.cobblemon.mod.common.Cobblemon
import com.nbp.cobblemon_smartphone.CobblemonSmartphone
import net.minecraft.resources.ResourceLocation

object PokeInfoDataProvider {

    data class SpeciesInfo(
        val speciesId: String,
        val name: String,
        val dexNumber: Int,
        val primaryType: String,
        val secondaryType: String?
    ) {
        constructor(name: String, dexNumber: Int, primaryType: String, secondaryType: String?) :
                this(name.lowercase(), name, dexNumber, primaryType, secondaryType)
    }

    data class StatsInfo(
        val hp: Int, val attack: Int, val defence: Int,
        val specialAttack: Int, val specialDefence: Int, val speed: Int
    ) {
        val total get() = hp + attack + defence + specialAttack + specialDefence + speed
    }

    data class AbilityInfo(val name: String, val isHidden: Boolean, val descriptionKey: String)

    data class LocalizedText(val key: String, val args: List<String> = emptyList())

    data class EvoInfo(val targetName: String, val methods: List<LocalizedText>)

    data class MoveInfo(
        val level: Int,
        val name: String,
        val method: String,
        val type: String,
        val category: String,
        val power: Int,
        val accuracy: Int
    )

    data class FormInfo(val name: String, val displayName: String)

    data class SpawnEntryData(
        val bucket: String,
        val weight: Float,
        val biomes: List<String>,
        val minLevel: Int,
        val maxLevel: Int,
        val context: String,
        val time: LocalizedText?,
        val conditions: List<LocalizedText>,
        val antiConditions: List<LocalizedText>
    )

    data class SpeciesDetail(
        val speciesId: String,
        val name: String,
        val dexNumber: Int,
        val primaryType: String,
        val secondaryType: String?,
        val height: Float,
        val weight: Float,
        val baseStats: StatsInfo,
        val evYield: StatsInfo,
        val abilities: List<AbilityInfo>,
        val preEvolution: String?,
        val evolutions: List<EvoInfo>,
        val moves: List<MoveInfo>,
        val catchRate: Int,
        val baseExp: Int,
        val growthRate: String,
        val baseFriendship: Int,
        val eggGroups: List<String>,
        val eggCycles: Int,
        val maleRatio: Float,
        val spawnEntries: List<SpawnEntryData>,
        val spawnBiomes: List<String>,
        val availableForms: List<FormInfo>,
        val selectedForm: String
    )

    private val CANONICAL_GEN_LABELS = setOf(
        "gen1", "gen2", "gen3", "gen4", "gen5", "gen6", "gen7", "gen7b", "gen8", "gen8a", "gen9"
    )

    fun isCanonicalSpecies(labels: Collection<String?>?): Boolean {
        if (labels.isNullOrEmpty()) return false
        val hasGen = labels.any { it != null && it in CANONICAL_GEN_LABELS }
        val isBetaOrCustom = labels.any { it != null && it.contains("beta", ignoreCase = true) }
        return hasGen && !isBetaOrCustom
    }

    fun isCanonicalSpecies(species: Species): Boolean =
        runCatching { isCanonicalSpecies(species.labels) }.getOrDefault(false)

    fun findSpecies(speciesId: String): Species? {
        val trimmed = speciesId.trim()
        if (trimmed.isEmpty()) return null

        val lower = trimmed.lowercase()

        if (lower.contains(':')) {
            val res = ResourceLocation.tryParse(lower)
            if (res != null) {
                val byId = PokemonSpecies.getByIdentifier(res)
                if (byId != null) return byId
            }
        }

        val stripped = lower.substringAfter(':')
        val cobbleRes = ResourceLocation.tryParse("cobblemon:$stripped")
        if (cobbleRes != null) {
            val byCobble = PokemonSpecies.getByIdentifier(cobbleRes)
            if (byCobble != null) return byCobble
        }

        PokemonSpecies.species.firstOrNull {
            it.resourceIdentifier.toString().equals(trimmed, ignoreCase = true) ||
                    it.resourceIdentifier.path.equals(stripped, ignoreCase = true) ||
                    it.name.equals(trimmed, ignoreCase = true) ||
                    it.name.equals(stripped, ignoreCase = true) ||
                    it.showdownId().equals(trimmed, ignoreCase = true) ||
                    it.showdownId().equals(stripped, ignoreCase = true)
        }?.let { return it }

        val dexNum = trimmed.toIntOrNull()
        if (dexNum != null) {
            val byDex = PokemonSpecies.getByPokedexNumber(dexNum)
            if (byDex != null) return byDex
        }

        return null
    }

    fun all(): List<SpeciesInfo> {
        data class SortableSpecies(
            val info: SpeciesInfo,
            val isCanonical: Boolean
        )

        val implemented = PokemonSpecies.implemented
        var skipped = 0

        val result = implemented.mapNotNull { species ->
            runCatching {
                val speciesId = species.resourceIdentifier?.toString()?.takeIf { it.isNotBlank() }
                    ?: return@runCatching null
                val name = (species.name as String?)?.takeIf { it.isNotBlank() }
                    ?: species.resourceIdentifier.path
                val primaryType = runCatching { (species.primaryType as Any?)?.let { species.primaryType.name } }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "normal"
                val secondaryType = runCatching { species.secondaryType?.name }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                val info = SpeciesInfo(
                    speciesId = speciesId,
                    name = name,
                    dexNumber = species.nationalPokedexNumber,
                    primaryType = primaryType,
                    secondaryType = secondaryType
                )
                SortableSpecies(info, isCanonicalSpecies(species))
            }.onFailure { e ->
                skipped++
                if (skipped <= 10) {
                    val id = runCatching { species.resourceIdentifier?.toString() }.getOrNull() ?: "<unknown>"
                    CobblemonSmartphone.LOGGER.warn("[PokeInfo] Skipping malformed species '{}'", id, e)
                }
            }.getOrNull()
        }.sortedWith(
            compareBy<SortableSpecies> {
                if (it.info.dexNumber > 0) it.info.dexNumber else Int.MAX_VALUE
            }.thenBy {
                !it.isCanonical
            }.thenBy {
                it.info.name.lowercase()
            }.thenBy {
                it.info.speciesId
            }
        ).map { it.info }

        if (skipped > 0) {
            CobblemonSmartphone.LOGGER.warn(
                "[PokeInfo] Skipped {} malformed species out of {} implemented",
                skipped,
                implemented.size
            )
        }
        return result
    }

    fun search(query: String): List<SpeciesInfo> {
        if (query.isBlank()) return all()
        val q = query.lowercase()
        return all().filter {
            it.name.lowercase().contains(q) ||
                    it.speciesId.lowercase().contains(q) ||
                    it.dexNumber.toString().startsWith(q)
        }
    }

    fun getDetail(speciesId: String, formName: String? = null): SpeciesDetail? {
        val species = findSpecies(speciesId) ?: return null
        if (formName != null && species.forms.none {
                it.name.equals(formName, ignoreCase = true) ||
                        it.formOnlyShowdownId().equals(formName, ignoreCase = true)
            }) return null
        return buildDetail(species, formName)
    }

    fun getDetail(dexNumber: Int, formName: String? = null): SpeciesDetail? {
        val species = PokemonSpecies.getByPokedexNumber(dexNumber) ?: return null
        return getDetail(species.resourceIdentifier.toString(), formName)
    }

    /** Builds every server-defined form in one response so form navigation needs no extra packets. */
    fun getAllDetails(speciesId: String): List<SpeciesDetail> {
        val species = findSpecies(speciesId) ?: return emptyList()
        return (listOf(species.standardForm) + species.forms)
            .distinctBy { it.name.lowercase() }
            .mapNotNull { form ->
                runCatching { buildDetail(species, form.name) }
                    .onFailure { e ->
                        CobblemonSmartphone.LOGGER.warn(
                            "[PokeInfo] Skipping malformed form '{}' for species '{}'",
                            form.name,
                            species.resourceIdentifier,
                            e
                        )
                    }
                    .getOrNull()
            }
    }

    fun getAllDetails(dexNumber: Int): List<SpeciesDetail> {
        val species = PokemonSpecies.getByPokedexNumber(dexNumber) ?: return emptyList()
        return getAllDetails(species.resourceIdentifier.toString())
    }

    private fun buildDetail(species: Species, formName: String? = null): SpeciesDetail {
        val form = if (formName != null) species.forms.firstOrNull {
            it.name.equals(formName, ignoreCase = true) ||
                    it.formOnlyShowdownId().equals(formName, ignoreCase = true)
        } else null
        val f = form ?: species.standardForm

        val abilities = f.abilities.toList().map { ability ->
            AbilityInfo(
                name = ability.template.name,
                isHidden = ability is HiddenAbility,
                descriptionKey = ability.template.description
            )
        }

        val evolutions = collectEvolutionChain(f)

        val moves = mutableListOf<MoveInfo>()
        val learnset = f.moves
        for ((level, moveList) in learnset.levelUpMoves) {
            for (template in moveList) {
                moves.add(
                    MoveInfo(
                        level = level, name = template.name, method = "level",
                        type = template.elementalType.name, category = template.damageCategory.name,
                        power = template.power.toInt(), accuracy = template.accuracy.toInt()
                    )
                )
            }
        }
        for (template in learnset.tmMoves) {
            moves.add(
                MoveInfo(
                    level = 0, name = template.name, method = "tm",
                    type = template.elementalType.name, category = template.damageCategory.name,
                    power = template.power.toInt(), accuracy = template.accuracy.toInt()
                )
            )
        }
        for (template in learnset.eggMoves) {
            moves.add(
                MoveInfo(
                    level = 0, name = template.name, method = "egg",
                    type = template.elementalType.name, category = template.damageCategory.name,
                    power = template.power.toInt(), accuracy = template.accuracy.toInt()
                )
            )
        }
        for (template in learnset.tutorMoves) {
            moves.add(
                MoveInfo(
                    level = 0, name = template.name, method = "tutor",
                    type = template.elementalType.name, category = template.damageCategory.name,
                    power = template.power.toInt(), accuracy = template.accuracy.toInt()
                )
            )
        }

        val preEvo = f.preEvolution?.species?.name

        val allForms = (listOf(species.standardForm) + species.forms).distinctBy { it.name }.map {
            FormInfo(
                name = it.name,
                displayName = "cobblemon.ui.pokedex.info.form.${it.formOnlyShowdownId()}"
            )
        }

        val matchingSpawnDetails = run {
            try {
                CobblemonSpawnPools.WORLD_SPAWN_POOL.details
                    .filterIsInstance<PokemonSpawnDetail>()
                    .filter { it.matchesSpecies(species) }
                    .filter { it.matchesSelectedForm(species, f) }
            } catch (_: Exception) {
                emptyList()
            }
        }

        return SpeciesDetail(
            speciesId = species.resourceIdentifier.toString(),
            name = species.name,
            dexNumber = species.nationalPokedexNumber,
            primaryType = runCatching { (f.primaryType as Any?)?.let { f.primaryType.name } }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: "normal",
            secondaryType = runCatching { f.secondaryType?.name }
                .getOrNull()
                ?.takeIf { it.isNotBlank() },
            height = f.height,
            weight = f.weight,
            baseStats = StatsInfo(
                hp = f.baseStats[Stats.HP] ?: 0,
                attack = f.baseStats[Stats.ATTACK] ?: 0,
                defence = f.baseStats[Stats.DEFENCE] ?: 0,
                specialAttack = f.baseStats[Stats.SPECIAL_ATTACK] ?: 0,
                specialDefence = f.baseStats[Stats.SPECIAL_DEFENCE] ?: 0,
                speed = f.baseStats[Stats.SPEED] ?: 0
            ),
            evYield = StatsInfo(
                hp = f.evYield[Stats.HP] ?: 0,
                attack = f.evYield[Stats.ATTACK] ?: 0,
                defence = f.evYield[Stats.DEFENCE] ?: 0,
                specialAttack = f.evYield[Stats.SPECIAL_ATTACK] ?: 0,
                specialDefence = f.evYield[Stats.SPECIAL_DEFENCE] ?: 0,
                speed = f.evYield[Stats.SPEED] ?: 0
            ),
            abilities = abilities,
            preEvolution = preEvo,
            evolutions = evolutions,
            moves = moves,
            catchRate = f.catchRate,
            baseExp = f.baseExperienceYield,
            growthRate = f.experienceGroup.name,
            baseFriendship = f.baseFriendship,
            eggGroups = f.eggGroups.map { eggGroupDisplayName(it.name) },
            eggCycles = species.eggCycles,
            maleRatio = f.maleRatio,
            spawnEntries = matchingSpawnDetails.map { it.toSpawnEntryData() },
            spawnBiomes = matchingSpawnDetails
                .flatMap { detail -> detail.conditions.flatMap { it.biomes.orEmpty() } }
                .map { registryLikeToString(it) }
                .distinct(),
            availableForms = allForms,
            selectedForm = f.name
        )
    }

    private fun buildEvoMethod(evo: Evolution): List<LocalizedText> {
        val baseMethod = when (evo) {
            // Cobblemon 1.20.1 exposes evolution requirements as opaque predicates, so the
            // minimum level is not available through its public API.
            is LevelUpEvolution -> localized("evolution.level_up")

            is TradeEvolution -> localized("evolution.trade")
            is ItemInteractionEvolution -> extractItemName(evo)
            is BlockClickEvolution -> localized("evolution.block_click", registryLikeToString(evo.requiredContext))
            else -> localized("evolution.special")
        }

        val extraCondition = if (evo.requirements.isNotEmpty()) {
            listOf(localized("evolution.special"))
        } else {
            emptyList()
        }
        return listOf(baseMethod) + extraCondition
    }

    private fun eggGroupDisplayName(name: String): String = when (name) {
        "MONSTER" -> "Monster"
        "WATER_1" -> "Water 1"
        "BUG" -> "Bug"
        "FLYING" -> "Flying"
        "FIELD" -> "Field"
        "FAIRY" -> "Fairy"
        "GRASS" -> "Grass"
        "HUMAN_LIKE" -> "Human-Like"
        "WATER_3" -> "Water 3"
        "MINERAL" -> "Mineral"
        "AMORPHOUS" -> "Amorphous"
        "WATER_2" -> "Water 2"
        "DITTO" -> "Ditto"
        "DRAGON" -> "Dragon"
        "UNDISCOVERED" -> "Undiscovered"
        else -> name.lowercase().replace('_', ' ')
    }

    private fun extractItemPredicateName(predicate: Any): LocalizedText? {
        return try {
            val itemsField = predicate::class.java.getDeclaredField("items")
            itemsField.isAccessible = true
            val itemsOpt = itemsField.get(predicate) as java.util.Optional<*>
            val holderSet = itemsOpt.orElse(null) ?: return null
            val stream = holderSet::class.java.getMethod("stream").invoke(holderSet) as java.util.stream.Stream<*>
            val holder = stream.findFirst().orElse(null) ?: return null
            val item = holder::class.java.getMethod("value").invoke(holder) as net.minecraft.world.item.Item
            LocalizedText(item.descriptionId)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractItemName(evo: ItemInteractionEvolution): LocalizedText {
        return try {
            val itemCondition = evo.requiredContext.item
            val identifier = (itemCondition as? com.cobblemon.mod.common.api.conditional.RegistryLikeIdentifierCondition<*>)
                ?.identifier
            if (identifier != null) {
                LocalizedText("item.${identifier.namespace}.${identifier.path}")
            } else {
                localized("evolution.item")
            }
        } catch (_: Exception) {
            localized("evolution.item")
        }
    }

    private fun collectEvolutionChain(form: FormData, visited: MutableSet<String> = mutableSetOf()): List<EvoInfo> {
        val species = form.species
        val visitKey = "${species.resourceIdentifier}:${form.name.lowercase()}"
        if (!visited.add(visitKey)) return emptyList()

        val result = mutableListOf<EvoInfo>()
        for (evo in form.evolutions) {
            val rawTarget = evo.result.species ?: continue
            val targetSpecies = try {
                findSpecies(rawTarget)
            } catch (_: Exception) {
                null
            }
            val targetName = targetSpecies?.name ?: rawTarget.split(":").last()

            result.add(EvoInfo(targetName = targetName, methods = buildEvoMethod(evo)))

            if (targetSpecies != null) {
                val targetForm = evo.result.form?.let { requestedForm ->
                    (listOf(targetSpecies.standardForm) + targetSpecies.forms).firstOrNull { form ->
                        form.name.equals(requestedForm, ignoreCase = true) ||
                                form.formOnlyShowdownId().equals(requestedForm, ignoreCase = true)
                    }
                }
                    ?: targetSpecies.getForm(evo.result.aspects)
                result.addAll(collectEvolutionChain(targetForm, visited))
            }
        }
        return result
    }

    private fun PokemonSpawnDetail.matchesSelectedForm(species: Species, selectedForm: FormData): Boolean {
        val formAspects = species.forms.flatMap { it.aspects }.toSet()
        return matchesSpawnForm(
            pokemon.form,
            pokemon.aspects,
            formAspects,
            selectedForm.name,
            selectedForm.formOnlyShowdownId(),
            selectedForm.aspects.toSet()
        )
    }

    private fun PokemonSpawnDetail.matchesSpecies(species: Species): Boolean {
        val configured = pokemon.species ?: return false
        return configured.equals(species.name, ignoreCase = true) ||
                configured.equals(species.resourceIdentifier.toString(), ignoreCase = true) ||
                configured.substringAfter(':').equals(species.resourceIdentifier.path, ignoreCase = true)
    }

    internal fun matchesSpawnForm(
        configuredForm: String?,
        configuredAspects: Set<String>,
        knownFormAspects: Set<String>,
        selectedName: String,
        selectedShowdownId: String,
        selectedAspects: Set<String>
    ): Boolean {
        if (configuredForm != null) {
            return configuredForm.equals(selectedName, ignoreCase = true) ||
                    configuredForm.equals(selectedShowdownId, ignoreCase = true)
        }
        val relevantAspects = configuredAspects.intersect(knownFormAspects)
        return relevantAspects.isEmpty() || relevantAspects.all { it in selectedAspects }
    }

// ─── Spawn entry helpers ───────────────────────────────────────────────

    internal fun PokemonSpawnDetail.toSpawnEntryData(): SpawnEntryData {
        val displayLevelRange = when {
            this.levelRange != null -> this.levelRange!!
            pokemon.level != null -> pokemon.level!!..pokemon.level!!
            else -> 1..Cobblemon.config.maxPokemonLevel
        }
        val time = conditions.flatMap { conditionTimeStrings(it) }.firstOrNull()

        return SpawnEntryData(
            bucket = bucket.name,
            weight = weight,
            biomes = conditions.flatMap { it.biomes.orEmpty() }
                .map { registryLikeToString(it) }
                .distinct(),
            minLevel = displayLevelRange.first,
            maxLevel = displayLevelRange.last,
            context = context.name,
            time = time,
            conditions = conditions.flatMap { conditionStrings(it, isAnti = false) },
            antiConditions = anticonditions.flatMap { conditionStrings(it, isAnti = true) }
        )
    }

    private fun conditionStrings(cond: SpawningCondition<*>, isAnti: Boolean): List<LocalizedText> {
        val list = mutableListOf<LocalizedText>()

        if (cond.canSeeSky == true) list.add(localized("condition.${if (isAnti) "no_sky" else "clear_sky"}"))
        if (cond.isRaining == true) list.add(localized("condition.${if (isAnti) "no_rain" else "rain"}"))
        if (cond.isThundering == true) list.add(localized("condition.${if (isAnti) "no_thunder" else "thunder"}"))
        if (readOptionalProperty(cond, "isSlimeChunk") == true) list.add(localized("condition.slime_chunk"))

        cond.moonPhase?.let { list.add(localized("condition.moon", it)) }

        if (cond.minLight != null || cond.maxLight != null) {
            val min = cond.minLight?.toString() ?: "0"
            val max = cond.maxLight?.toString() ?: "15"
            list.add(localized("condition.light", min, max))
        }

        cond.dimensions?.forEach { dim -> list.add(localized("condition.value", dim.toString())) }

        cond.structures?.forEach { struct ->
            try {
                struct.left().ifPresent { res -> list.add(localized("condition.value", res.toString())) }
            } catch (_: Exception) {
                try {
                    struct.right().ifPresent { tag -> list.add(localized("condition.value", "#${tag.location()}")) }
                } catch (_: Exception) {
                }
            }
        }

        // Subclass-specific fields (use if-chains so parent + child fields are both extracted)
        if (cond is com.cobblemon.mod.common.api.spawning.condition.AreaTypeSpawningCondition<*>) {
            cond.neededNearbyBlocks?.forEach { block ->
                list.add(localized("condition.value", registryLikeToString(block)))
            }
            if (cond.minHeight != null || cond.maxHeight != null) {
                val minH = cond.minHeight?.toString() ?: "-"
                val maxH = cond.maxHeight?.toString() ?: "-"
                list.add(localized("condition.height", minH, maxH))
            }
        }
        if (cond is com.cobblemon.mod.common.api.spawning.condition.GroundedTypeSpawningCondition<*>) {
            cond.neededBaseBlocks?.forEach { block ->
                list.add(localized("condition.base", registryLikeToString(block)))
            }
        }
        if (cond is com.cobblemon.mod.common.api.spawning.condition.SubmergedTypeSpawningCondition<*>) {
            cond.fluid?.let { list.add(localized("condition.fluid", registryLikeToString(it))) }
            cond.fluidIsSource?.let { if (it) list.add(localized("condition.source_fluid")) }
            if (cond.minDepth != null || cond.maxDepth != null) {
                val minD = cond.minDepth?.toString() ?: "-"
                val maxD = cond.maxDepth?.toString() ?: "-"
                list.add(localized("condition.depth", minD, maxD))
            }
        }
        if (cond is com.cobblemon.mod.common.api.spawning.condition.SurfaceTypeSpawningCondition<*>) {
            cond.fluid?.let { list.add(localized("condition.fluid", registryLikeToString(it))) }
        }
        if (cond.javaClass.simpleName == "FishingSpawningCondition") {
            readOptionalProperty(cond, "rod")?.let { list.add(localized("condition.rod", it.toString())) }
            (readOptionalProperty(cond, "neededNearbyBlocks") as? Iterable<*>)?.forEach { block ->
                if (block != null) list.add(localized("condition.value", block.toString()))
            }
            readOptionalProperty(cond, "bait")?.let { list.add(localized("condition.bait", it.toString())) }
            readOptionalProperty(cond, "rodType")?.let { list.add(localized("condition.rod_type", it.toString())) }
            val minLure = readOptionalProperty(cond, "minLureLevel")
            val maxLure = readOptionalProperty(cond, "maxLureLevel")
            if (minLure != null || maxLure != null) {
                val minL = minLure?.toString() ?: "-"
                val maxL = maxLure?.toString() ?: "-"
                list.add(localized("condition.lure", minL, maxL))
            }
        }

        return list
    }

    private fun <T> registryLikeToString(cond: com.cobblemon.mod.common.api.conditional.RegistryLikeCondition<T>): String {
        return when (cond) {
            is com.cobblemon.mod.common.api.conditional.RegistryLikeIdentifierCondition<*> -> cond.identifier.path
            is com.cobblemon.mod.common.api.conditional.RegistryLikeTagCondition<*> -> "#${cond.tag.location()}"
            else -> cond.toString()
        }
    }

    private fun readOptionalProperty(instance: Any, name: String): Any? = try {
        val capitalized = name.replaceFirstChar { it.uppercase() }
        val getter = instance.javaClass.methods.firstOrNull {
            it.parameterCount == 0 && (it.name == "get$capitalized" || it.name == "is$capitalized")
        }
        getter?.invoke(instance) ?: instance.javaClass.declaredFields.firstOrNull { it.name == name }
            ?.let { field -> field.isAccessible = true; field.get(instance) }
    } catch (_: Exception) {
        null
    }

    private fun conditionTimeStrings(cond: SpawningCondition<*>): List<LocalizedText> {
        val timeRange = cond.timeRange ?: return emptyList()
        return listOf(timeRangeToName(timeRange))
    }

    private fun timeRangeToName(timeRange: TimeRange): LocalizedText {
        for ((name, tr) in TimeRange.timeRanges) {
            if (name == "any") continue
            if (tr.ranges == timeRange.ranges) return localized("time.$name")
        }
        return localized("condition.value", timeRange.ranges.joinToString(", ") { "${it.first}-${it.last}" })
    }

    private fun localized(key: String, vararg args: Any): LocalizedText = LocalizedText(
        key = "cobblemon_smartphone.pokeinfo.$key",
        args = args.map(Any::toString)
    )
}
