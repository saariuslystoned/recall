package org.freesilicon.recall

import org.freesilicon.recall.engine.VectorMath
import org.junit.Assert.assertEquals
import org.junit.Test

class VectorMathTest {
    @Test
    fun nonFiniteComponentInvalidatesTheWholeEmbedding() {
        val zero = VectorMath.quantize(FloatArray(2))
        for (invalid in listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            assertEquals(zero, VectorMath.quantize(floatArrayOf(1f, invalid)))
        }
    }

    @Test
    fun degenerateVectorsCannotProduceASemanticHit() {
        val unit = VectorMath.quantize(floatArrayOf(1f, 0f))
        val invalid = listOf(
            VectorMath.quantize(floatArrayOf()),
            VectorMath.quantize(floatArrayOf(1f)),
            VectorMath.quantize(FloatArray(2)),
            unit.copy(norm = Float.NaN),
            unit.copy(norm = Float.POSITIVE_INFINITY),
        )
        for (vector in invalid) {
            assertEquals(0f, VectorMath.cosineSimilarity(unit, vector), 0f)
            assertEquals(0f, VectorMath.cosineSimilarity(vector, unit), 0f)
        }
        assertEquals(1f, VectorMath.cosineSimilarity(unit, unit), 0f)
    }
}
