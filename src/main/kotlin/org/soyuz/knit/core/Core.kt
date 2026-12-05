package org.soyuz.knit.core


/**
 *  Applies [transform] to this value if [condition] is true,
 *  or returns the original value otherwise.
 */
inline fun <T> T.mapIf(
    condition: Boolean,
    transform: (T) -> T
): T = if (condition) transform(this) else this


/**
 * Repeatedly executes [action] until [condition] is satisfied,
 * returning the first result for which [condition] is true.
 *
 * [action] is executed at least once.
 *
 * The function may never return if [condition] is never satisfied.
 *
 * Exceptions thrown by [action] or [condition] are propagated
 */
inline fun <T> repeatUntil(
    action: () -> T,
    condition: (T) -> Boolean
): T {
    while (true) {
        val result = action()
        if (condition(result)) return result
    }
}

/**
 * Combines an iterable of [Result] values into a single [Result]
 * containing a list of their successful values.
 *
 * Returns the first failure encountered, without evaluating
 * subsequent elements. Successful values retain iteration order.
 *
 * An empty iterable produces a successful empty list.
 */
fun <T> Iterable<Result<T>>.sequence(): Result<List<T>> {
    val values = ArrayList<T>()

    for (result in this) {
        if (result.isFailure) return Result.failure(result.exceptionOrNull()!!)
        values += result.getOrThrow()
    }

    return Result.success(values)
}

/**
 * Returns a memoized version of this function.
 *
 * Results are cached using argument equality. Successful results,
 * including null values, are cached; exceptions are not.
 *
 * The cache is unbounded and is not thread-safe.
 *
 * Arguments should have stable [equals] and [hashCode] implementations,
 * and this function should produce consistent results for equal arguments.
 */
fun <P, R> ((P) -> R).memoized(): (P) -> R {
    val cache = HashMap<P, R>()

    return { argument ->
        if (cache.containsKey(argument)) {
            @Suppress("UNCHECKED_CAST")
            cache[argument] as R
        } else {
            this(argument).also { cache[argument] = it }
        }
    }
}

/**
 * A lazy value that can be invalidated and initialized again.
 *
 * Calling [reset] discards the cached value without invoking
 * the initializer.
 *
 * This interface does not guarantee thread safety.
 */
interface ResettableLazy<out T>: Lazy<T> {
    fun reset()
}

private class ResettableLazyImpl<T>(
    private val initializer: () -> T,
) : ResettableLazy<T> {
    private object Uninitialized

    private var cached: Any? = Uninitialized

    override val value: T
        get() {
            if (cached === Uninitialized) {
                cached = initializer()
            }

            @Suppress("UNCHECKED_CAST")
            return cached as T
        }

    override fun isInitialized(): Boolean = cached !== Uninitialized

    override fun reset() {
        cached = Uninitialized
    }
}

/**
 * Creates a resettable lazy value.
 *
 * The initializer runs on the first access to [Lazy.value]
 * after creation or reset. If initialization throws, the
 * next access attempts initialization again.
 *
 * This implementation is not thread-safe.
 */
fun <T> resettableLazy(
    initializer: () -> T
): ResettableLazy<T> = ResettableLazyImpl(initializer)


inline fun <A, B, R> Result<A>.zip(
    other: Result<B>,
    transform: (A, B) -> R
): Result<R> {
    return this.fold(
        onSuccess = { a ->
            other.map{ b -> transform(a, b) }
        },
        onFailure = {
            Result.failure(it)
        }
    )
}

inline fun <T> Result<T>.recoverWith(
    transform: (Throwable) -> Result<T>
): Result<T> = fold(
    onSuccess =  { this },
    onFailure = transform
)


fun <T> Sequence<T>.takeUntil(
    predicate: (T) -> Boolean
): Sequence<T> {
    return sequence {
        for (element in this@takeUntil) {
            val shouldStop = predicate(element)
            yield(element)
            if (shouldStop) break
        }
    }
}