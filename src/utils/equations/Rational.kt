package utils.equations

import java.math.BigInteger

/** An exact fraction in lowest terms, with a positive denominator. */
class Rational private constructor(val numerator: BigInteger, val denominator: BigInteger) : Comparable<Rational> {
    operator fun unaryMinus(): Rational = of(-numerator, denominator)

    operator fun plus(other: Rational): Rational = of(
        numerator * other.denominator + other.numerator * denominator,
        denominator * other.denominator,
    )

    operator fun minus(other: Rational): Rational = this + -other

    operator fun times(other: Rational): Rational = of(numerator * other.numerator, denominator * other.denominator)

    operator fun div(other: Rational): Rational = of(numerator * other.denominator, denominator * other.numerator)

    override fun compareTo(other: Rational): Int =
        (numerator * other.denominator).compareTo(other.numerator * denominator)

    fun toLongExact(): Long {
        if (denominator != BigInteger.ONE) throw ArithmeticException("Not an integer: $this")
        return numerator.longValueExact()
    }

    override fun equals(other: Any?): Boolean =
        other is Rational && numerator == other.numerator && denominator == other.denominator

    override fun hashCode(): Int = 31 * numerator.hashCode() + denominator.hashCode()

    override fun toString(): String = if (denominator == BigInteger.ONE) "$numerator" else "$numerator/$denominator"

    companion object {
        val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)
        val ONE = Rational(BigInteger.ONE, BigInteger.ONE)

        fun of(numerator: Long, denominator: Long = 1): Rational =
            of(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator))

        fun of(numerator: BigInteger, denominator: BigInteger = BigInteger.ONE): Rational {
            if (denominator.signum() == 0) throw ArithmeticException("Zero denominator")
            if (numerator.signum() == 0) return ZERO
            val gcd = numerator.gcd(denominator)
            val divisor = if (denominator.signum() < 0) -gcd else gcd
            return Rational(numerator / divisor, denominator / divisor)
        }
    }
}
