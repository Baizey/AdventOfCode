package utils.equations

/** Exact Gaussian elimination for rational coefficients and values from [space]. */
class LinearSolver<T>(private val space: LinearSpace<T>) {
    /** [variables] can also declare variables that do not occur in any equation. */
    fun solve(
        equations: Iterable<LinearEquation<T>>,
        variables: Iterable<String> = emptyList(),
    ): LinearSolution<T> {
        val names = variables.toSortedSet()
        val pivots = mutableMapOf<String, LinearEquation<T>>()

        for (equation in equations) {
            names.addAll(equation.terms.keys)
            val terms = equation.terms.filterValues { it != Rational.ZERO }.toMutableMap()
            var rhs = equation.rhs
            while (terms.isNotEmpty()) {
                // Using one order throughout ensures each cancellation advances to a later variable.
                val name = terms.keys.minOrNull()!!
                val coefficient = terms.getValue(name)
                val pivot = pivots[name]
                if (pivot == null) {
                    val normalized = terms.mapValues { (_, value) -> value / coefficient }
                    pivots[name] = LinearEquation(normalized, space.scale(rhs, Rational.ONE / coefficient))
                    break
                }
                addScaled(terms, pivot.terms, -coefficient)
                rhs = space.add(rhs, space.scale(pivot.rhs, -coefficient))
            }
            if (terms.isEmpty() && !space.isZero(rhs)) return LinearSolution.Inconsistent
        }

        val freeVariables = names - pivots.keys
        val expressions = mutableMapOf<String, LinearExpression<T>>()
        for (name in names.reversed()) {
            val pivot = pivots[name]
            if (pivot == null) {
                expressions[name] = LinearExpression(space.zero, mapOf(name to Rational.ONE))
                continue
            }
            var constant = pivot.rhs
            val terms = mutableMapOf<String, Rational>()
            for ((other, coefficient) in pivot.terms) {
                if (other == name) continue
                val expression = expressions.getValue(other)
                constant = space.add(constant, space.scale(expression.constant, -coefficient))
                addScaled(terms, expression.terms, -coefficient)
            }
            expressions[name] = LinearExpression(constant, terms)
        }

        return if (freeVariables.isEmpty()) {
            LinearSolution.Unique(names.associateWith { expressions.getValue(it).constant })
        } else {
            LinearSolution.Underdetermined(freeVariables, names.associateWith { expressions.getValue(it) })
        }
    }

    private fun addScaled(to: MutableMap<String, Rational>, from: Map<String, Rational>, factor: Rational) {
        for ((name, coefficient) in from) {
            val next = (to[name] ?: Rational.ZERO) + coefficient * factor
            if (next == Rational.ZERO) to.remove(name) else to[name] = next
        }
    }
}
