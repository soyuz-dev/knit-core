# Knit

**Vanilla+ Kotlin.**

Knit is a lightweight collection of Kotlin utilities designed to complement the standard library with useful, idiomatic extensions.

## Philosophy

Knit aims to feel like an extension of Kotlin itself, rather than a separate framework.

The 4 golden rules of Knit are: 

1. **Idiomatic**: Follows Kotlin's existing conventions and semantics.
2. **Lightweight**: No external runtime dependencies.
3. **Predictable**: Explicit, documented behavioural guarantees.
4. **Composable**: Small utilities that work naturally with existing Kotlin APIs.

## Modules

| Module      | Description                                                       |
|-------------|-------------------------------------------------------------------|
| `knit-core` | General-purpose Kotlin utilities and standard library extensions. |

## Getting started

Knit is currently in development and is not yet published to a public package repository.

### Requirements

- Kotlin 2.3.10
- JDK 21

### Building from source

```shell
./gradlew build
```

### Running tests

```shell
./gradlew test
```

All public utilities are available under:

```kotlin
import org.soyuz.knit.core.*
```

## API overview

| Utility          | Description                                                     |
|------------------|-----------------------------------------------------------------|
| `mapIf`          | Conditionally transform a value.                                |
| `applyIf`        | Conditionally configure a receiver.                             |
| `repeatUntil`    | Repeat an operation until a condition is satisfied.             |
| `sequence`       | Combine an iterable of results into a single result.            |
| `zip`            | Combine two successful results.                                 |
| `recoverWith`    | Recover a failed result using another result.                   |
| `memoized`       | Cache function return values by argument.                       |
| `resettableLazy` | Create a lazy value that can be reset.                          |
| `takeUntil`      | Lazily consume elements up to and including a matching element. |

## Usage

### Conditional operations

#### `mapIf`

Transforms a value only when a condition is satisfied.

```kotlin
val value = 10.mapIf(true) { it * 2 }
// 20
```

A predicate-based overload is also available:

```kotlin
val value = 10.mapIf({ it > 5 }) { it * 2 }
// 20
```

#### `applyIf`

Conditionally executes a block with the original value as its receiver, returning that receiver.

```kotlin
val items = mutableListOf(1, 2, 3)
    .applyIf(true) { add(4) }
    .applyIf(false) { clear() } // does not execute

// [1, 2, 3, 4]
```

```kotlin
val items = mutableListOf(1, 2, 3)
    .applyIf({ it.size < 5 }) {
        add(4)
    }
```

### Control flow

#### `repeatUntil`

Repeatedly executes an operation until its result satisfies a condition.

```kotlin
var attempts = 0

val result = repeatUntil(
    action = { ++attempts },
    condition = { it >= 5 },
)

// 5
```

The action is executed at least once.

### Result operations

#### `sequence`

Combines an iterable of results into a single result containing a list of successful values.

```kotlin
val result = listOf(
    Result.success(1),
    Result.success(2),
    Result.success(3),
).sequence()

// Success([1, 2, 3])
```

If any result fails, the first encountered failure is returned.

#### `zip`

Combines two successful results using a transformation.

```kotlin
val result = Result.success(10)
    .zip(Result.success(20)) { a, b ->
        a + b
    }

// Success(30)
```

If either result fails, its original exception is preserved. If both fail, the receiver's exception takes precedence.

#### `recoverWith`

Recovers a failed result using an operation that itself returns a result.

```kotlin
val result = Result.failure<String>(
    IllegalStateException("Unavailable")
).recoverWith {
    Result.success("Fallback")
}

// Success(Fallback)
```

Unlike `recover`, the recovery operation can return another failed result.

Exceptions thrown by the transformations in `zip` and `recoverWith` propagate directly rather than being captured in a failed result.

### Function utilities

#### `memoized`

Returns a function that caches successful return values by argument.

```kotlin
val square = { n: Int -> n * n }.memoized()

square(5) // Computed
square(5) // Cached
```

- Arguments are compared using equality and hashing.
- Null return values are cached.
- Thrown exceptions are not cached.
- The cache is unbounded.
- The returned function is not thread-safe.

### Lazy initialization

#### `resettableLazy`

Creates a lazy value whose initialization state can be reset.

```kotlin
var count = 0

val lazyValue = resettableLazy { ++count }

lazyValue.value // 1
lazyValue.value // 1

lazyValue.reset()

lazyValue.value // 2
```

`ResettableLazy<T>` extends Kotlin's `Lazy<T>` interface.

Resetting discards the cached value without immediately invoking the initializer. Failed initialization attempts are retried on subsequent access.

The provided implementation is not thread-safe.

### Sequence operations

#### `takeUntil`

Returns elements up to and including the first element satisfying a predicate.

```kotlin
val result = sequenceOf(1, 2, 3, 4, 5)
    .takeUntil { it == 3 }
    .toList()

// [1, 2, 3]
```

Unlike `takeWhile`, the terminating element is included.

The operation is lazy and does not consume elements beyond the terminating element.

## Documentation

All public APIs are currently documented using KDoc, including their behavioural guarantees, exception handling, laziness, and thread-safety characteristics where applicable.

## Project status

Knit is under active development. New utilities are added where they provide practical value without unnecessarily expanding the API surface.