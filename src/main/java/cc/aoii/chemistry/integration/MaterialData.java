// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Change only the supplying mod's built-in data. Tags are additive, so an ordinary higher priority
 * recipe pack cannot remove a missing ID from another pack's contribution to a shared tag.
 * Nothing here runs on saved worlds, external data packs or registry lookups.
 */
public final class MaterialData {
    private static final Map<String, MaterialData> PACKS = new ConcurrentHashMap<>();
    private static final Pattern ID = Pattern.compile("\"([a-z0-9_.-]+:[a-z0-9_./-]+)\"");

    private final Map<String, String> replacements;
    private final Set<Identifier> excluded;
    private final Set<Identifier> structures;

    private MaterialData(String mod, Map<String, Identifier> targets,
                         Set<Identifier> excluded, Set<Identifier> structures) {
        var names = new HashMap<String, String>();
        targets.forEach((path, target) -> names.put(mod + ":" + path, target.toString()));
        this.replacements = Map.copyOf(names);
        this.excluded = Set.copyOf(excluded);
        this.structures = Set.copyOf(structures);
    }

    /** Targets use this mod's registry paths. Resource exclusions are namespaced, including shared tags. */
    public static void register(String mod, Map<String, Identifier> targets,
                                Set<Identifier> excluded, Set<Identifier> structures) {
        var data = new MaterialData(mod, targets, excluded, structures);
        if (PACKS.putIfAbsent("mod/" + mod, data) != null) {
            throw new IllegalStateException("Duplicate material data for " + mod);
        }
    }

    public static PackResources apply(PackResources pack) {
        var data = PACKS.get(pack.packId());
        return data == null ? pack : data.new Resources(pack);
    }

    private @Nullable IoSupplier<InputStream> resource(Identifier id, IoSupplier<InputStream> source) {
        if (excluded.contains(id)) return null;
        if (structures.contains(id)) return () -> structure(source);
        if (!id.getPath().endsWith(".json")) return source;
        return () -> {
            try (var in = source.get()) {
                var json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                // Replace whole identifiers only. Tag references, filenames and recipe suffixes are distinct.
                String mapped = ID.matcher(json).replaceAll(match -> {
                    String result = replacements.get(match.group(1));
                    return result == null ? match.group() : "\"" + result + "\"";
                });
                return new ByteArrayInputStream(mapped.getBytes(StandardCharsets.UTF_8));
            }
        };
    }

    private InputStream structure(IoSupplier<InputStream> source) throws IOException {
        CompoundTag structure;
        try (var in = source.get()) {
            structure = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
        }
        palette(structure.getListOrEmpty("palette"));
        for (var entry : structure.getListOrEmpty("palettes")) {
            if (entry instanceof ListTag palette) palette(palette);
        }
        var bytes = new ByteArrayOutputStream();
        NbtIo.writeCompressed(structure, bytes);
        return new ByteArrayInputStream(bytes.toByteArray());
    }

    private void palette(ListTag states) {
        states.compoundStream().forEach(state -> {
            var name = replacements.get(state.getStringOr("Name", ""));
            if (name != null) state.putString("Name", name);
        });
    }

    private final class Resources implements PackResources {
        private final PackResources pack;

        private Resources(PackResources pack) {
            this.pack = pack;
        }

        @Override
        public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
            var in = pack.getResource(type, id);
            return type == PackType.SERVER_DATA && in != null ? resource(id, in) : in;
        }

        @Override
        public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
            if (type != PackType.SERVER_DATA) {
                pack.listResources(type, namespace, directory, output);
                return;
            }
            pack.listResources(type, namespace, directory, (id, in) -> {
                var mapped = resource(id, in);
                if (mapped != null) output.accept(id, mapped);
            });
        }

        @Override public PackLocationInfo location() { return pack.location(); }
        @Override public boolean isHidden() { return pack.isHidden(); }
        @Override public Set<String> getNamespaces(PackType type) { return pack.getNamespaces(type); }
        @Override public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
            return pack.getRootResource(path);
        }
        @Override public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) throws IOException {
            return pack.getMetadataSection(type);
        }
        @Override public void close() { pack.close(); }
    }
}
