package net.yiran.jeitetra.data;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.ImprovementData;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.schematic.SchematicDefinition;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** One read-only index per set of Tetra data stores. Never retains players or item stacks. */
public final class TetraDataIndex {
    private static volatile TetraDataIndex current;
    private final Map<ResourceLocation, MaterialData> materialSource;
    private final Map<ResourceLocation, ImprovementData[]> improvementSource;
    private final Map<ResourceLocation, SchematicDefinition> schematicSource;
    private final List<MaterialData> materials;
    private final List<ImprovementData> improvements;
    private final Map<String, List<Integer>> materialPositions = new HashMap<>();
    private final Map<ItemEffect, List<MaterialData>> byEffect = new HashMap<>();
    private final Map<String, Int2ObjectOpenHashMap<ImprovementData>> byImprovement = new HashMap<>();
    private final Map<String, Int2ObjectOpenHashMap<GlyphData>> glyphs = new HashMap<>();

    public static TetraDataIndex get() {
        var data = DataManager.instance;
        var index = current;
        // Both DataStore and MergingDataStore replace the map on reload or packet sync.
        if (index == null || index.materialSource != data.materialData.getData()
                || index.improvementSource != data.improvementData.getData()
                || index.schematicSource != data.schematicData.getData()) {
            index = new TetraDataIndex(data.materialData.getData(), data.improvementData.getData(), data.schematicData.getData());
            current = index;
        }
        return index;
    }

    public static void invalidate() {
        current = null;
    }

    TetraDataIndex(Map<ResourceLocation, MaterialData> materialSource,
                   Map<ResourceLocation, ImprovementData[]> improvementSource,
                   Map<ResourceLocation, SchematicDefinition> schematicSource) {
        this.materialSource = materialSource;
        this.improvementSource = improvementSource;
        this.schematicSource = schematicSource;
        var allMaterials = new ArrayList<MaterialData>();
        for (var material : materialSource.values()) {
            if (material == null || material.key == null) continue;
            materialPositions.computeIfAbsent(material.key, k -> new ArrayList<>()).add(allMaterials.size());
            allMaterials.add(material);
            // EffectData.contains checks levelMap, including zero levels, unlike getValues().
            if (material.effects != null && material.effects.levelMap != null) {
                for (var effect : material.effects.levelMap.keySet()) {
                    byEffect.computeIfAbsent(effect, k -> new ArrayList<>()).add(material);
                }
            }
        }
        materials = List.copyOf(allMaterials);
        byEffect.replaceAll((effect, list) -> List.copyOf(list));

        var allImprovements = new ArrayList<ImprovementData>();
        for (var group : improvementSource.values()) {
            if (group == null) continue;
            for (var improvement : group) {
                if (improvement == null || improvement.key == null) continue;
                allImprovements.add(improvement);
                byImprovement.computeIfAbsent(improvement.key, k -> new Int2ObjectOpenHashMap<>())
                        .putIfAbsent(improvement.level, improvement);
            }
        }
        improvements = List.copyOf(allImprovements);

        for (var schematic : schematicSource.values()) {
            if (schematic == null || schematic.outcomes == null) continue;
            for (var outcome : schematic.outcomes) {
                if (outcome == null || outcome.improvements == null) continue;
                outcome.improvements.forEach((key, level) -> {
                    if (key == null || level == null) return;
                    var levels = glyphs.computeIfAbsent(key, k -> new Int2ObjectOpenHashMap<>());
                    // Preserve the first matching schematic, even when it has no glyph.
                    if (!levels.containsKey(level.intValue())) levels.put(level.intValue(), schematic.glyph);
                });
            }
        }
    }

    public List<MaterialData> materials() {
        return materials;
    }

    public List<ImprovementData> improvements() {
        return improvements;
    }

    public List<MaterialData> materialsForEffect(ItemEffect effect) {
        return byEffect.getOrDefault(effect, List.of());
    }

    // Check every slash boundary: both "metal/iron" and "iron" can be valid keys.
    private int matchVariant(String variant, @Nullable BitSet matches) {
        int first = materials.size();
        for (int i = variant.indexOf('/'); i >= 0; i = variant.indexOf('/', i + 1)) {
            var positions = materialPositions.get(variant.substring(i + 1));
            if (positions == null) continue;
            first = Math.min(first, positions.get(0));
            if (matches != null) {
                for (int position : positions) matches.set(position);
            }
        }
        return first;
    }

    @Nullable
    public MaterialData materialForVariant(String variant) {
        int first = matchVariant(variant, null);
        return first < materials.size() ? materials.get(first) : null;
    }

    public List<MaterialData> materialsForVariants(Iterable<String> variants) {
        var matches = new BitSet();
        for (var variant : variants) {
            if (variant != null) matchVariant(variant, matches);
        }
        return matches.stream().mapToObj(materials::get).toList();
    }

    @Nullable
    public ImprovementData improvement(String key, int level) {
        var levels = byImprovement.get(key);
        return levels == null ? null : levels.get(level);
    }

    @Nullable
    public GlyphData glyph(ImprovementData improvement) {
        var levels = glyphs.get(improvement.key);
        return levels == null ? null : levels.get(improvement.level);
    }
}
