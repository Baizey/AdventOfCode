package utils.equations

/** The operations a value type must support to be used with rational equation coefficients. */
interface LinearSpace<T> {
    val zero: T
    fun add(left: T, right: T): T
    fun scale(value: T, factor: Rational): T
    fun isZero(value: T): Boolean = value == zero
}

object RationalSpace : LinearSpace<Rational> {
    override val zero = Rational.ZERO
    override fun add(left: Rational, right: Rational): Rational = left + right
    override fun scale(value: Rational, factor: Rational): Rational = value * factor
}

/** Pair two spaces to solve both components with the same equation coefficients. */
fun <A, B> LinearSpace<A>.pairedWith(other: LinearSpace<B>): LinearSpace<Pair<A, B>> {
    val first = this
    return object : LinearSpace<Pair<A, B>> {
        override val zero = first.zero to other.zero

        override fun add(left: Pair<A, B>, right: Pair<A, B>): Pair<A, B> =
            first.add(left.first, right.first) to other.add(left.second, right.second)

        override fun scale(value: Pair<A, B>, factor: Rational): Pair<A, B> =
            first.scale(value.first, factor) to other.scale(value.second, factor)

        override fun isZero(value: Pair<A, B>): Boolean = first.isZero(value.first) && other.isZero(value.second)
    }
}
