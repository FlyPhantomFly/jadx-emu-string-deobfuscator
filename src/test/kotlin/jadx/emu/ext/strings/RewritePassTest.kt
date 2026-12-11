package jadx.emu.ext.strings

import jadx.api.JadxArgs
import jadx.api.JadxDecompiler
import jadx.plugins.emu.api.EmuContext
import jadx.plugins.emu.api.EmuExtensionContext
import jadx.plugins.emu.exec.EngineContext
import jadx.plugins.emu.exec.ExecLimits
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory
import java.lang.reflect.Proxy

/** The rewrite pass inside a real jadx decompile of an assembled dex. */
class RewritePassTest {
    private val decoder = """
.class public Lrw/D;
.super Ljava/lang/Object;
.method public static b([B)Ljava/lang/String;
    .registers 5
    const/4 v0, 0
    aget-byte v1, p0, v0
    xor-int/lit8 v1, v1, 0
    array-length v3, p0
    new-array v2, v3, [B
    aput-byte v1, v2, v0
    new-instance v3, Ljava/lang/String;
    invoke-direct {v3, v2}, Ljava/lang/String;-><init>([B)V
    return-object v3
.end method
.method public static t(I)Ljava/lang/String;
    .registers 4
    const/4 v0, 4
    new-array v0, v0, [C
    const/4 v1, 0
    const/16 v2, 0x9
    xor-int/lit8 v2, v2, 0
    int-to-char v2, v2
    aput-char v2, v0, v1
    const/4 v1, 1
    const/16 v2, 0xd
    int-to-char v2, v2
    aput-char v2, v0, v1
    const/4 v1, 2
    const/16 v2, 0x2a
    int-to-char v2, v2
    aput-char v2, v0, v1
    const/4 v1, 3
    const/16 v2, 0x2f
    int-to-char v2, v2
    aput-char v2, v0, v1
    new-instance v1, Ljava/lang/String;
    invoke-direct {v1, v0}, Ljava/lang/String;-><init>([C)V
    return-object v1
.end method
"""
    private val user = """
.class public Lrw/U;
.super Ljava/lang/Object;
.method public static keep([Ljava/lang/Object;)Ljava/lang/String;
    .registers 4
    const/4 v0, 1
    new-array v0, v0, [B
    const/4 v1, 0
    const/16 v2, 0x41
    aput-byte v2, v0, v1
    aput-object v0, p0, v1
    invoke-static {v0}, Lrw/D;->b([B)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
.method public static controls()Ljava/lang/String;
    .registers 1
    const/4 v0, 0
    invoke-static {v0}, Lrw/D;->t(I)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
"""

    private fun decompile(comment: Boolean): String {
        val file = EmuTestDex.assembleFile(decoder, user)
        val source = jadx.plugins.emu.exec.input.DexInputSource.load(file)
        val limits = ExecLimits(maxMillis = 2000)
        val engine = EngineContext(source, limits)
        val log = LoggerFactory.getLogger("rewrite-test")
        val emu = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(EmuContext::class.java)) { _, m, a ->
            when (m.name) {
                "getSource" -> source; "getLimits" -> limits; "getEngine" -> engine
                "descriptorOf" -> "L" + (a!![0] as String).replace('.', '/') + ";"
                else -> throw UnsupportedOperationException(m.name)
            }
        } as EmuContext
        val ctx = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(EmuExtensionContext::class.java)) { _, m, _ ->
            when (m.name) { "getEmu" -> emu; "getLog" -> log; else -> throw UnsupportedOperationException(m.name) }
        } as EmuExtensionContext
        val args = JadxArgs().apply { inputFiles.add(file); isSkipResources = true }
        JadxDecompiler(args).use { jadx ->
            jadx.addCustomPass(StringRewritePass(ctx, StringsOptions().apply { registerOptions(); setOptions(mapOf("comment" to if (comment) "yes" else "no")) }))
            jadx.load()
            return jadx.classes.first { it.fullName == "rw.U" }.code
        }
    }

    @Test fun aStoreOfTheDecodersArgumentSurvivesTheFold() {
        val code = decompile(comment = false)
        assertTrue(code.contains("return \"A\";"), code)
        assertTrue(code.contains("objArr[0] = "), code)
    }

    @Test fun theCommentEscapesControlCharactersAndCannotCloseAComment() {
        val code = decompile(comment = true)
        val line = code.lines().first { "jadx-emu strings" in it }
        assertTrue(line.contains("""\t\r*/"""), line)
        assertTrue(line.trimStart().startsWith("//"), line)
        assertFalse(line.contains("\t") || line.contains("\r"), line)
    }
}
