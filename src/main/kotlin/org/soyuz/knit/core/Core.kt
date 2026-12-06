
package org.soyuz.knit.core

/**
 * Returns the result of applying [transform] to this value if
 * [condition] is `true`, or this value unchanged otherwise.
 *
 * [transform] is invoked exactly once if [condition] is `true`,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [transform] are propagated.
 */
inline fun <T> T.mapIf(
    condition: Boolean,
    transform: (T) -> T,
): T = if (condition) transform(this) else this

/**
 * Returns the result of applying [transform] to this value if
 * [predicate] returns `true`, or this value unchanged otherwise.
 *
 * [predicate] is evaluated exactly once with this value.
 * [transform] is invoked exactly once if the predicate is satisfied,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [predicate] or [transform] are propagated.
 */
inline fun <T> T.mapIf(
    predicate: (T) -> Boolean,
    transform: (T) -> T,
): T = mapIf(predicate(this), transform)

/**
 * Repeatedly invokes [action] until its returned value satisfies
 * [condition], then returns that value.
 *
 * [action] is invoked at least once. [condition] is evaluated
 * exactly once for each value produced by [action].
 *
 * If the condition is never satisfied, this function may never return.
 *
 * Exceptions thrown by [action] or [condition] are propagated.
 */
inline fun <T> repeatUntil(
    action: () -> T,
    condition: (T) -> Boolean,
): T {
    while (true) {
        val result = action()
        if (condition(result)) return result
    }
}

/**
 * Combines this iterable of [Result] values into a single [Result]
 * containing a list of their successful values in iteration order.
 *
 * If any result is a failure, returns a failure containing the first
 * encountered exception without consuming subsequent elements.
 *
 * An empty iterable produces a successful empty list.
 *
 * Exceptions thrown while iterating over this iterable are propagated
 * rather than encapsulated in the returned result.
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
 * Returns a memoized version of this function that caches successful
 * return values for each distinct argument.
 *
 * Arguments are compared using equality and hashing.
 * Null return values are cached, but thrown exceptions are not.
 *
 * The cache is unbounded and retains its entries for the lifetime
 * of the returned function.
 *
 * Arguments should have stable [Any.equals] and [Any.hashCode]
 * implementations while cached. This function should produce
 * consistent results for equal arguments.
 *
 * The returned function is not thread-safe.
 */
fun <P, R> ((P) -> R).memoized(): (P) -> R {
    val cache = HashMap<P, R>()

    return { argument ->
        cache.getOrPutNullable(argument) { this(argument) }
    }
}

/**
 * A lazy value whose initialization state can be reset.
 *
 * After being reset, the value is initialized again upon its next access.
 *
 * This interface does not guarantee thread safety.
 */
interface ResettableLazy<out T> : Lazy<T> {

    /**
     * Discards the cached value and restores the uninitialized state
     * without invoking the initializer.
     *
     * Has no effect if the value is already uninitialized.
     */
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
 * Creates a [ResettableLazy] that computes its value using [initializer]
 * upon first access and caches it until reset.
 *
 * If initialization throws an exception, the value remains uninitialized
 * and initialization is attempted again upon subsequent access.
 *
 * Null values are supported and cached normally.
 *
 * The returned instance is not thread-safe.
 */
fun <T> resettableLazy(
    initializer: () -> T,
): ResettableLazy<T> = ResettableLazyImpl(initializer)

/**
 * Combines this result and [other] using [transform] if both are successful,
 * returning a successful result containing the transformed value.
 *
 * If either result is a failure, returns a failure containing its original
 * exception without invoking [transform].
 *
 * If both results are failures, this result's exception takes precedence.
 *
 * [transform] is invoked exactly once if both results are successful.
 * Exceptions thrown by [transform] are propagated rather than
 * encapsulated in the returned result.
 */
inline fun <A, B, R> Result<A>.zip(
    other: Result<B>,
    transform: (A, B) -> R,
): Result<R> {
    return this.fold(
        onSuccess = { a ->
            other.map { b -> transform(a, b) }
        },
        onFailure = {
            Result.failure(it)
        },
    )
}

/**
 * Returns this result unchanged if it is successful, or the result
 * of invoking [transform] with its original exception if it is a failure.
 *
 * Unlike [Result.recover], the recovery operation itself may return
 * a failed result.
 *
 * [transform] is invoked exactly once if this result is a failure,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [transform] are propagated rather than
 * encapsulated in the returned result.
 */
inline fun <T> Result<T>.recoverWith(
    transform: (Throwable) -> Result<T>,
): Result<T> = fold(
    onSuccess = { this },
    onFailure = transform,
)

/**
 * Returns a sequence containing elements from this sequence up to
 * and including the first element satisfying [predicate].
 *
 * If no element satisfies [predicate], all elements are returned.
 *
 * [predicate] is evaluated lazily, exactly once for each element
 * processed during iteration, before that element is yielded.
 *
 * No elements beyond the first matching element are consumed
 * from the source sequence.
 *
 * Exceptions thrown by [predicate] are propagated during iteration.
 *
 * The operation is intermediate and stateful.
 */
fun <T> Sequence<T>.takeUntil(
    predicate: (T) -> Boolean,
): Sequence<T> {
    return sequence {
        for (element in this@takeUntil) {
            val shouldStop = predicate(element)
            yield(element)
            if (shouldStop) break
        }
    }
}

/**
 * Executes [block] with this value as its receiver if [condition]
 * is `true`, and returns the original receiver.
 *
 * [block] is invoked exactly once if [condition] is `true`,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [block] are propagated.
 */
inline fun <T> T.applyIf(
    condition: Boolean,
    block: T.() -> Unit,
): T {
    if (condition) block()
    return this
}

/**
 * Executes [block] with this value as its receiver if [predicate]
 * returns `true`, and returns the original receiver.
 *
 * [predicate] is evaluated exactly once with this value.
 * [block] is invoked exactly once if the predicate is satisfied,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [predicate] or [block] are propagated.
 */
inline fun <T> T.applyIf(
    predicate: (T) -> Boolean,
    block: T.() -> Unit,
): T = applyIf(predicate(this), block)

/**
 * Returns the value associated with [key] if the key is present,
 * or computes, stores and returns the result of [defaultValue] otherwise.
 *
 * Unlike [getOrPut], an existing null value is treated as present.
 *
 * [defaultValue] is invoked exactly once if the key is absent,
 * and is not invoked otherwise.
 *
 * Exceptions thrown by [defaultValue] are propagated.
 *
 * This operation is not guaranteed to be atomic.
 */
inline fun <K, V> MutableMap<K, V>.getOrPutNullable(
    key: K,
    defaultValue: () -> V,
): V {
    return if (key !in this) {
        val answer = defaultValue()
        put(key, answer)
        answer
    } else {
        val value = get(key)
        @Suppress("UNCHECKED_CAST")
        value as V
    }
}

/**
 * Returns the result of invoking [transform] with the successful value,
 * or a failure containing the original exception if this result is a failure.
 *
 * Unlike [Result.map], [transform] itself returns a result,
 * allowing operations to be chained without nesting results.
 *
 * [transform] is invoked exactly once on success,
 * and is not invoked on failure.
 *
 * Exceptions thrown by [transform] are propagated rather than
 * encapsulated in the returned result.
 */
inline fun <T, R> Result<T>.flatMap(
    transform: (T) -> Result<R>,
): Result<R> = fold(
    onSuccess = transform,
    onFailure = { Result.failure(it) }
)


/**
 * Returns a sequence that repeatedly iterates over this sequence.
 *
 * A new iterator is obtained from the source for each traversal.
 * If any traversal is empty, the resulting sequence terminates.
 *
 * Source elements are not cached. Subsequent traversals may produce
 * different elements if the source is non-deterministic.
 *
 * The source must support repeated iteration for cycling to continue
 * beyond the first traversal.
 *
 * The operation is lazy and uses constant auxiliary memory.
 */
fun <T> Sequence<T>.cycle(): Sequence<T> = sequence {
        while (true) {
            val iterator = this@cycle.iterator()
            if (iterator.hasNext()) yieldAll(iterator)
            else break
        }
    }

/**
 * Returns a sequence that repeatedly yields the elements of this sequence,
 * caching them during the first traversal.
 *
 * Elements are cached lazily as they are yielded. Once the source is
 * exhausted, subsequent cycles replay the cached elements in order.
 *
 * If the source is empty, the resulting sequence is empty.
 *
 * Each iterator maintains its own cache and traverses the source once.
 * Sources constrained to a single traversal are supported, but the
 * resulting sequence cannot be iterated repeatedly in that case.
 *
 * The operation is lazy and uses memory proportional to the number
 * of source elements cached. For infinite sources, the cache grows
 * without bound as elements are consumed.
 */
fun <T> Sequence<T>.cycleCaching(): Sequence<T> {
    return sequence {
        val cache = ArrayList<T>()
        for (element in this@cycleCaching) {
            cache += element
            yield(element)
        }
        if (cache.isEmpty()) return@sequence
        while (true) {
            yieldAll(cache)
        }
    }
}