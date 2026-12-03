import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.ClassReader;
import jdk.internal.org.objectweb.asm.ClassVisitor;
import jdk.internal.org.objectweb.asm.ClassWriter;
import jdk.internal.org.objectweb.asm.MethodVisitor;
import jdk.internal.org.objectweb.asm.Opcodes;

public final class InstallHook {
    private static final String TOOLBAR = "com/charlesproxy/gui/cOTv.class";
    private static final String FACTORY = "(Lcom/charlesproxy/gui/CharlesFrame;)Ljavax/swing/JToolBar;";

    public static void main(String[] args) throws Exception {
        byte[] bytecode;
        try (var jar = new ZipFile(args[0]); var entry = jar.getInputStream(jar.getEntry(TOOLBAR))) {
            bytecode = entry.readAllBytes();
        }
        // The local build tool reads Java 22 classes. Restore the original
        // version during emission. The input instructions and frames are retained.
        int originalMajor = Byte.toUnsignedInt(bytecode[7]);
        if (bytecode[6] != 0 || originalMajor != 69) {
            throw new IllegalArgumentException("Unexpected Charles class version");
        }
        bytecode[7] = 66;
        var reader = new ClassReader(bytecode);
        var writer = new ClassWriter(reader, 0);
        int[] inserted = {0};
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override public void visit(int version, int access, String name, String signature,
                                        String superName, String[] interfaces) {
                super.visit(originalMajor, access, name, signature, superName, interfaces);
            }

            @Override public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                        String signature, String[] exceptions) {
                var visitor = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!descriptor.equals(FACTORY)) return visitor;
                return new MethodVisitor(Opcodes.ASM9, visitor) {
                    @Override public void visitInsn(int opcode) {
                        if (opcode == Opcodes.ARETURN) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,
                                "com/charlesproxy/gui/LocalChineseUi", "install", "()V", false);
                            inserted[0]++;
                        }
                        super.visitInsn(opcode);
                    }
                };
            }
        }, 0);
        if (inserted[0] != 1) throw new IllegalStateException("Toolbar factory layout changed");
        var target = Path.of(args[1]).resolve(TOOLBAR);
        Files.createDirectories(target.getParent());
        Files.write(target, writer.toByteArray());
    }
}
