package utils.equations

/** A sparse equation: the sum of [terms] times their named variables equals [rhs]. */
data class LinearEquation<T>(val terms: Map<String, Rational>, val rhs: T) {
    companion object {
        fun <T> of(rhs: T, vararg terms: Pair<String, Long>): LinearEquation<T> {
            val coefficients = terms.groupingBy { it.first }
                .fold(Rational.ZERO) { sum, (_, coefficient) -> sum + Rational.of(coefficient) }
            return LinearEquation(coefficients, rhs)
        }
    }
}

/** A constant plus a weighted sum of free variables. */
data class LinearExpression<T>(val constant: T, val terms: Map<String, Rational>) {
    fun evaluate(space: LinearSpace<T>, values: Map<String, T>): T =
        terms.entries.fold(constant) { sum, (name, coefficient) ->
            space.add(sum, space.scale(values.getValue(name), coefficient))
        }
}

sealed interface LinearSolution<out T> {
    data class Unique<T>(val values: Map<String, T>) : LinearSolution<T>

    /** Expressions include every variable; a free variable's expression is that variable itself. */
    data class Underdetermined<T>(
        val freeVariables: Set<String>,
        val expressions: Map<String, LinearExpression<T>>,
    ) : LinearSolution<T>

    data object Inconsistent : LinearSolution<Nothing>

    /** A variable can be fixed even if the whole system has free variables. */
    fun fixedValue(name: String): T? = when (this) {
        is Unique -> values[name]
        is Underdetermined -> expressions[name]?.takeIf { it.terms.isEmpty() }?.constant
        Inconsistent -> null
    }
}
