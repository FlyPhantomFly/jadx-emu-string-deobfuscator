package jadx.emu.ext.strings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * The fork walk keeps the register reference marks from one step to the next. A boxed Integer 0 that a call
 * returned is a real object; without its mark the next step read it as the null encoding, so `aput-object`
 * stored null and the decoder saw a different argument than the app passes.
 */
class ForkCaptureTest {
    private val src = EmuTestDex.assemble(
        """
.class public Lfx/H;
.super Ljava/lang/Object;
.method public static d([Ljava/lang/Object;)Ljava/lang/String;
    .registers 4
    const/4 v2, 0
    xor-int/lit8 v2, v2, 1
    const/4 v0, 0
    aget-object v1, p0, v0
    if-nez v1, :boxed
    const-string v0, "argument-was-null"
    return-object v0
    :boxed
    const-string v0, "argument-was-boxed"
    return-object v0
.end method
""",
        """
.class public Lfx/U;
.super Ljava/lang/Object;
.method public static m(I)Ljava/lang/String;
    .registers 4
    if-eqz p0, :go
    const/4 p0, 0
    :go
    const/4 v0, 1
    new-array v0, v0, [Ljava/lang/Object;
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    const/4 v2, 0
    aput-object v1, v0, v2
    invoke-static {v0}, Lfx/H;->d([Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
""",
    )

    @Test fun aBoxedZeroKeepsItsMarkAcrossForkSteps() {
        val m = EmuTestDex.method(src, "Lfx/U;", "m(I)Ljava/lang/String;")
        val values = StringDecryptor(src).recoverRaw(m).values.toSet()
        assertEquals(setOf("argument-was-boxed"), values)
    }
}
