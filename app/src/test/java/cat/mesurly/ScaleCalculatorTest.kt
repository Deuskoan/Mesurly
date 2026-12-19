package cat.mesurly

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class ScaleCalculatorTest {
    private fun n(value: String) = BigDecimal(value)

    @Test
    fun calculatesScaleAcrossDifferentUnits() {
        assertEquals(0, n("100").compareTo(ScaleCalculator.scale(
            n("2"), ScaleCalculator.Unit.CM, n("2"), ScaleCalculator.Unit.M)))
    }

    @Test
    fun calculatesDrawingInSelectedUnit() {
        assertEquals(0, n("20").compareTo(ScaleCalculator.drawing(
            n("100"), n("2"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.MM)))
    }

    @Test
    fun calculatesRealMeasurementInSelectedUnit() {
        assertEquals(0, n("2").compareTo(ScaleCalculator.real(
            n("100"), n("20"), ScaleCalculator.Unit.MM, ScaleCalculator.Unit.M)))
    }

    @Test
    fun supportsEnlargementAndFractionalResults() {
        assertEquals(0, n("0.5").compareTo(ScaleCalculator.scale(
            n("4"), ScaleCalculator.Unit.CM, n("2"), ScaleCalculator.Unit.CM)))
        assertEquals(0, n("0.25").compareTo(ScaleCalculator.real(
            n("0.5"), n("0.5"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.M)))
    }

    @Test
    fun roundsCalculatedValuesToTwoDecimalPlaces() {
        assertEquals(0, n("0.33").compareTo(ScaleCalculator.scale(
            n("3"), ScaleCalculator.Unit.M, n("1"), ScaleCalculator.Unit.M)))
        assertEquals(0, n("33.33").compareTo(ScaleCalculator.drawing(
            n("3"), n("0.1"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.MM)))
        assertEquals(0, n("0.33").compareTo(ScaleCalculator.real(
            n("1"), n("0.333"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.M)))
    }

    @Test
    fun roundsHalfUp() {
        assertEquals(0, n("0.13").compareTo(ScaleCalculator.real(
            n("1"), n("0.125"), ScaleCalculator.Unit.M, ScaleCalculator.Unit.M)))
    }
}
