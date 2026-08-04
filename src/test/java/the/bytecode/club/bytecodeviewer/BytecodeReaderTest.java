package the.bytecode.club.bytecodeviewer;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;
import the.bytecode.club.bytecodeviewer.api.ASMUtil;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that ASMUtil can read a Java 25 (class version 69) class file and
 * that the parsed constant pool entries match the expected values.
 *
 * The fixture class (Hello) was compiled with {@code javac --release 25} and
 * its bytes are embedded directly so the test has no dependency on javac at
 * runtime.
 *
 * Fixture source:
 * <pre>
 * public class Hello {
 *     private static final String MESSAGE = "hello";
 *     public static String greet() { return MESSAGE; }
 * }
 * </pre>
 */
class BytecodeReaderTest
{
    /**
     * Hello.class compiled with --release 25 (major version 69), embedded as
     * a byte-array literal so the test is self-contained.
     */
    private static final byte[] HELLO_CLASS_BYTES = {
        -54, -2, -70, -66, 0, 0, 0, 69, 0, 20, 10, 0, 2, 0, 3, 7, 0, 4, 12,
        0, 5, 0, 6, 1, 0, 16, 106, 97, 118, 97, 47, 108, 97, 110, 103, 47, 79,
        98, 106, 101, 99, 116, 1, 0, 6, 60, 105, 110, 105, 116, 62, 1, 0, 3,
        40, 41, 86, 7, 0, 8, 1, 0, 5, 72, 101, 108, 108, 111, 8, 0, 10, 1, 0,
        5, 104, 101, 108, 108, 111, 1, 0, 7, 77, 69, 83, 83, 65, 71, 69, 1, 0,
        18, 76, 106, 97, 118, 97, 47, 108, 97, 110, 103, 47, 83, 116, 114, 105,
        110, 103, 59, 1, 0, 13, 67, 111, 110, 115, 116, 97, 110, 116, 86, 97,
        108, 117, 101, 1, 0, 4, 67, 111, 100, 101, 1, 0, 15, 76, 105, 110, 101,
        78, 117, 109, 98, 101, 114, 84, 97, 98, 108, 101, 1, 0, 5, 103, 114,
        101, 101, 116, 1, 0, 20, 40, 41, 76, 106, 97, 118, 97, 47, 108, 97,
        110, 103, 47, 83, 116, 114, 105, 110, 103, 59, 1, 0, 10, 83, 111, 117,
        114, 99, 101, 70, 105, 108, 101, 1, 0, 10, 72, 101, 108, 108, 111, 46,
        106, 97, 118, 97, 0, 33, 0, 7, 0, 2, 0, 0, 0, 1, 0, 26, 0, 11, 0, 12,
        0, 1, 0, 13, 0, 0, 0, 2, 0, 9, 0, 2, 0, 1, 0, 5, 0, 6, 0, 1, 0, 14,
        0, 0, 0, 29, 0, 1, 0, 1, 0, 0, 0, 5, 42, -73, 0, 1, -79, 0, 0, 0, 1,
        0, 15, 0, 0, 0, 6, 0, 1, 0, 0, 0, 1, 0, 9, 0, 16, 0, 17, 0, 1, 0, 14,
        0, 0, 0, 27, 0, 1, 0, 0, 0, 0, 0, 3, 18, 9, -80, 0, 0, 0, 1, 0, 15, 0,
        0, 0, 6, 0, 1, 0, 0, 0, 3, 0, 1, 0, 18, 0, 0, 0, 2, 0, 19
    };

    @Test
    void readClassFile()
    {
        ClassNode cn = ASMUtil.bytesToNode(HELLO_CLASS_BYTES);

        // --- class-file version -------------------------------------------------
        // Java 25 == major version 69 (44 + 25 = 69), cf. Opcodes.V25
        assertEquals(Opcodes.V25, cn.version,
            "class file major version should be 69 (Java 25)");

        // --- class metadata -----------------------------------------------------
        assertEquals("Hello", cn.name, "class name");
        assertEquals("java/lang/Object", cn.superName, "super class");

        // --- fields -------------------------------------------------------------
        assertEquals(1, cn.fields.size(), "expected exactly one field");

        FieldNode messageField = cn.fields.get(0);
        assertEquals("MESSAGE", messageField.name, "field name");
        assertEquals("Ljava/lang/String;", messageField.desc, "field descriptor");
        // ACC_PRIVATE | ACC_STATIC | ACC_FINAL
        assertTrue((messageField.access & Opcodes.ACC_PRIVATE) != 0, "field should be private");
        assertTrue((messageField.access & Opcodes.ACC_STATIC) != 0, "field should be static");
        assertTrue((messageField.access & Opcodes.ACC_FINAL) != 0, "field should be final");
        // The ConstantValue attribute is surfaced by ASM as FieldNode.value
        assertEquals("hello", messageField.value, "ConstantValue pool entry for MESSAGE");

        // --- methods ------------------------------------------------------------
        // <init>()V and greet()Ljava/lang/String;
        assertEquals(2, cn.methods.size(), "expected exactly two methods");

        MethodNode init = findMethod(cn, "<init>", "()V");
        assertNotNull(init, "<init>()V should be present");

        MethodNode greet = findMethod(cn, "greet", "()Ljava/lang/String;");
        assertNotNull(greet, "greet()Ljava/lang/String; should be present");
        assertTrue((greet.access & Opcodes.ACC_PUBLIC) != 0, "greet should be public");
        assertTrue((greet.access & Opcodes.ACC_STATIC) != 0, "greet should be static");
    }

    // -------------------------------------------------------------------------

    private static MethodNode findMethod(ClassNode cn, String name, String desc)
    {
        for (MethodNode mn : cn.methods)
        {
            if (mn.name.equals(name) && mn.desc.equals(desc))
                return mn;
        }
        return null;
    }
}
