// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.classfile.Annotation;
import java.lang.classfile.AnnotationValue;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.constantpool.MemberRefEntry;
import java.lang.classfile.instruction.FieldInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.reflect.AccessFlag;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.jar.JarFile;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Read the compiled annotations and the pinned bytecode without loading Minecraft, NeoForge or either mod. */
class PinnedMixinsTest {
    private static final ClassFile CLASS_FILE = ClassFile.of();

    @Test
    void stellaris() throws IOException {
        verify("stellaris", "stellaris", 7);
    }

    @Test
    void extraBotany() throws IOException {
        verify("extrabotany", "extra-botany-revived", 3);
    }

    private static Path dependency(String slug) throws IOException {
        String override = System.getProperty("chemistry." + slug);
        if (override != null) return Path.of(override);
        var pin = Path.of("../../pack/mods/" + slug + ".pw.toml");
        assumeTrue(Files.isRegularFile(pin), "Use a pack checkout or supply the mod JAR");
        var hash = Pattern.compile("(?m)^hash = \"([0-9a-f]+)\"").matcher(Files.readString(pin));
        assertTrue(hash.find(), slug);
        var cached = Path.of("../../local/pack-downloads", hash.group(1));
        assumeTrue(Files.isRegularFile(cached), "Pinned download not cached");
        return cached;
    }

    private static void verify(String mod, String slug, int count) throws IOException {
        var path = Path.of("src/main/resources/gregtech_chemistry." + mod + ".mixins.json");
        var config = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        String prefix = "/" + config.get("package").getAsString().replace('.', '/') + "/";
        int checked = 0;
        try (var jar = new JarFile(dependency(slug).toFile())) {
            for (var side : List.of("mixins", "client")) {
                for (var member : config.getAsJsonArray(side)) {
                    String name = prefix + member.getAsString() + ".class";
                    try (var stream = PinnedMixinsTest.class.getResourceAsStream(name)) {
                        assertNotNull(stream, name);
                        verifyMixin(CLASS_FILE.parse(stream.readAllBytes()), jar);
                        checked++;
                    }
                }
            }
        }
        assertEquals(count, checked, mod);
    }

    private static AnnotationValue value(Annotation annotation, String name) {
        return annotation.elements().stream().filter(e -> e.name().equalsString(name))
                .map(e -> e.value()).findFirst().orElse(null);
    }

    private static List<String> strings(Annotation annotation, String key) {
        return ((AnnotationValue.OfArray) Objects.requireNonNull(value(annotation, key))).values().stream()
                .map(v -> ((AnnotationValue.OfString) v).stringValue()).toList();
    }

    private static void verifyMixin(ClassModel mixin, JarFile jar) throws IOException {
        var marker = mixin.findAttribute(Attributes.runtimeInvisibleAnnotations()).orElseThrow().annotations()
                .stream().filter(a -> a.className().equalsString("Lorg/spongepowered/asm/mixin/Mixin;"))
                .findFirst().orElseThrow();
        String target = strings(marker, "targets").getFirst().replace('.', '/') + ".class";
        var member = jar.getJarEntry(target);
        assertNotNull(member, target);
        ClassModel original;
        try (var stream = jar.getInputStream(member)) {
            original = CLASS_FILE.parse(stream.readAllBytes());
        }
        int checked = 0;
        for (var method : mixin.methods()) {
            var annotations = method.findAttribute(Attributes.runtimeVisibleAnnotations());
            if (annotations.isEmpty()) continue;
            for (var injection : annotations.get().annotations()) {
                String type = injection.className().stringValue();
                if (!type.endsWith("/Inject;") && !type.endsWith("/Redirect;")) continue;
                verifyHandler(original, method, injection, type.endsWith("/Redirect;"));
                checked++;
            }
        }
        assertTrue(checked > 0, target);
    }

    private static void verifyHandler(ClassModel original, MethodModel handler, Annotation injection, boolean redirect) {
        int sites = 0;
        String anchor = null;
        if (redirect) {
            var location = value(injection, "at");
            if (location instanceof AnnotationValue.OfArray array) {
                assertEquals(1, array.values().size());
                location = array.values().getFirst();
            }
            var at = ((AnnotationValue.OfAnnotation) location).annotation();
            anchor = ((AnnotationValue.OfString) value(at, "target")).stringValue();
        }
        for (String selector : strings(injection, "method")) {
            var targets = original.methods().stream().filter(method -> {
                String name = method.methodName().stringValue();
                return selector.equals(name) || selector.equals(name + method.methodType().stringValue());
            }).toList();
            assertEquals(1, targets.size(), selector);
            var method = targets.getFirst();
            assertEquals(method.flags().has(AccessFlag.STATIC), handler.flags().has(AccessFlag.STATIC), selector);
            String descriptor = handler.methodType().stringValue();
            if (!redirect) {
                String target = method.methodType().stringValue();
                String callback = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo"
                        + (target.endsWith(")V") ? "" : "Returnable") + ";)V";
                String parameters = target.substring(0, target.indexOf(')'));
                assertTrue(descriptor.equals("(" + callback) || descriptor.equals(parameters + callback),
                        selector + " cannot call " + descriptor);
                sites++;
                continue;
            }
            int before = sites;
            for (var code : method.code().orElseThrow()) {
                if (code instanceof InvokeInstruction call && anchor.equals(symbol(call.method(), ""))) {
                    String receiver = call.opcode() == Opcode.INVOKESTATIC ? ""
                            : "L" + call.method().owner().asInternalName() + ";";
                    String args = call.method().type().stringValue().substring(1);
                    assertEquals("(" + receiver + args, descriptor, selector);
                    sites++;
                }
                if (code instanceof FieldInstruction field && anchor.equals(symbol(field.field(), ":"))) {
                    assertEquals(Opcode.GETSTATIC, field.opcode(), selector);
                    assertEquals("()" + field.field().type().stringValue(), descriptor, selector);
                    sites++;
                }
            }
            assertTrue(sites > before, selector + " no longer references " + anchor);
        }
        int expected = value(injection, "require") instanceof AnnotationValue.OfInt n ? n.intValue() : 1;
        assertEquals(expected, sites, handler.methodName().stringValue());
    }

    private static String symbol(MemberRefEntry member, String separator) {
        return "L" + member.owner().asInternalName() + ";" + member.name().stringValue()
                + separator + member.type().stringValue();
    }
}
