package jadx.emu.ext.strings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * The static reconstruction only claims a value the method's code fixes. An array filled on two branches has no
 * single value at the call, and a static field the method writes before reading it does not hold its initializer
 * value there; in both cases the emulated run decides.
 */
class StaticReconstructionTest {
    private val decoders = """
.class public Lsr/D;
.super Ljava/lang/Object;
.field public static f:Ljava/lang/String;
.method static constructor <clinit>()V
    .registers 1
    const-string v0, "P"
    sput-object v0, Lsr/D;->f:Ljava/lang/String;
    return-void
.end method
.method public static b([B)Ljava/lang/String;
    .registers 4
    const/4 v0, 0
    aget-byte v1, p0, v0
    xor-int/lit8 v1, v1, 0
    aput-byte v1, p0, v0
    new-instance v2, Ljava/lang/String;
    invoke-direct {v2, p0}, Ljava/lang/String;-><init>([B)V
    return-object v2
.end method
.method public static s(Ljava/lang/String;)Ljava/lang/String;
    .registers 4
    invoke-virtual {p0}, Ljava/lang/String;->toCharArray()[C
    move-result-object v0
    const/4 v1, 0
    aget-char v2, v0, v1
    xor-int/lit8 v2, v2, 0
    int-to-char v2, v2
    aput-char v2, v0, v1
    new-instance v1, Ljava/lang/String;
    invoke-direct {v1, v0}, Ljava/lang/String;-><init>([C)V
    return-object v1
.end method
"""

    private val src = EmuTestDex.assemble(
        decoders,
        """
.class public Lsr/U;
.super Ljava/lang/Object;
.method public static branches(I)Ljava/lang/String;
    .registers 4
    const/4 v0, 1
    new-array v0, v0, [B
    const/4 v1, 0
    if-eqz p0, :other
    const/16 v2, 0x41
    aput-byte v2, v0, v1
    goto :call
    :other
    const/16 v2, 0x42
    aput-byte v2, v0, v1
    :call
    invoke-static {v0}, Lsr/D;->b([B)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
.method public static rewritten()Ljava/lang/String;
    .registers 2
    const-string v0, "Q"
    sput-object v0, Lsr/D;->f:Ljava/lang/String;
    sget-object v0, Lsr/D;->f:Ljava/lang/String;
    invoke-static {v0}, Lsr/D;->s(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
""",
    )

    private fun values(name: String, sig: String) =
        StringDecryptor(src).recoverRaw(EmuTestDex.method(src, "Lsr/U;", "$name$sig")).values.toSet()

    @Test fun anArrayFilledOnTwoBranchesHasNoSingleValue() =
        assertEquals(emptySet<String>(), values("branches", "(I)Ljava/lang/String;"))

    @Test fun aFieldWrittenBeforeTheReadIsNotItsInitializerValue() =
        assertEquals(setOf("Q"), values("rewritten", "()Ljava/lang/String;"))
}
