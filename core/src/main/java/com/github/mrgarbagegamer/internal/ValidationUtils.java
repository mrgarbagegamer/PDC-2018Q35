package com.github.mrgarbagegamer.internal;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableList;

import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongLists;
import it.unimi.dsi.fastutil.shorts.ShortList;
import it.unimi.dsi.fastutil.shorts.ShortLists;

// TODO: Write Javadocs
@ExcludeFromGeneratedCoverage
public final class ValidationUtils {
    private ValidationUtils() { throw utilityClassError("ValidationUtils"); }

    public static <T> T mustNotBeNull(@Nullable T obj, String fieldName) {
        return checkNotNull(obj, "%s must not be null", fieldName);
    }

    // Method to ensure a list isn't empty (typed to allow the return of a fastutil list)
    public static <T extends @Nullable Object, U extends List<T>> U mustNotBeEmpty(@Nullable U list,
            String fieldName) {
        U checkedList = mustNotBeNull(list, fieldName);
        checkArgument(!checkedList.isEmpty(), "%s must not be empty", fieldName);
        return checkedList;
    }

    private static <T> T mustNotContainNullElements(@Nullable T element, String listName,
            int index) {
        return checkNotNull(element, "%s must not contain null elements (null element at index %s)",
                listName, index);
    }

    // TODO: Remove this method and rename immutableCopyOfNonNullList() to copyOfNonNullList()
    public static <T> List<T> copyOfNonNullList(@Nullable List<? extends @Nullable T> list,
            String fieldName) {
        List<? extends @Nullable T> checkedList = mustNotBeNull(list, fieldName);
        // Check for null list elements and throw a descriptive exception if any are found.
        for (int i = 0; i < checkedList.size(); i++)
            mustNotContainNullElements(checkedList.get(i), fieldName, i);

        @SuppressWarnings("NullAway") // We've validated that the list doesn't contain null elements
                                      // and List.copyOf() returns a list without nulls, so this is
                                      // safe.
        List<T> copiedList = List.copyOf(checkedList);
        return copiedList;
    }

    // TODO: Update callers to use this method instead of copyOfNonNullList()
    public static <T> ImmutableList<T> immutableCopyOfNonNullList(
            @Nullable List<? extends @Nullable T> list, String fieldName) {
        // Fast-path: If the input is an ImmutableList<? extends T>, we can avoid a builder
        // allocation and let ImmutableList.copyOf() handle the unchecked cast to ImmutableList<T>
        if (list instanceof ImmutableList<? extends T> immutable)
            return ImmutableList.copyOf(immutable);

        List<? extends @Nullable T> checkedList = mustNotBeNull(list, fieldName);

        ImmutableList.Builder<T> builder = ImmutableList
                .builderWithExpectedSize(checkedList.size());

        // Check for null list elements and throw a descriptive exception if any are found.
        for (int i = 0; i < checkedList.size(); i++)
            builder.add(mustNotContainNullElements(checkedList.get(i), fieldName, i));

        return builder.build();
    }

    public static ShortList copyOfNonNullShortList(@Nullable List<? extends @Nullable Short> list,
            String fieldName) {
        List<? extends @Nullable Short> checkedList = mustNotBeNull(list, fieldName);

        // 1. Fast-path: all empty lists (whether ShortLists.EMPTY_LIST, empty ShortArrayList, etc.)
        if (checkedList.isEmpty())
            return ShortList.of();

        // 2. Fast-path: input is of type ShortLists.Singleton (doesn't use an array, so immutable)
        if (checkedList instanceof ShortLists.Singleton singleton)
            return singleton;

        // 3. Fast-path: input is already a fastutil ShortList (no boxing/null checks required)
        if (checkedList instanceof ShortList shortList)
            return ShortList.of(shortList.toShortArray());

        // 4. Fallback: generic List<Short> requiring null validation and unboxing
        short[] array = new short[checkedList.size()];
        for (int i = 0; i < checkedList.size(); i++)
            array[i] = mustNotContainNullElements(checkedList.get(i), fieldName, i);

        return ShortList.of(array);
    }

    public static IntList copyOfNonNullIntList(@Nullable List<? extends @Nullable Integer> list,
            String fieldName) {
        List<? extends @Nullable Integer> checkedList = mustNotBeNull(list, fieldName);

        if (checkedList.isEmpty())
            return IntList.of();

        if (checkedList instanceof IntLists.Singleton singleton)
            return singleton;

        if (checkedList instanceof IntList intList)
            return IntList.of(intList.toIntArray());

        int[] array = new int[checkedList.size()];
        for (int i = 0; i < checkedList.size(); i++)
            array[i] = mustNotContainNullElements(checkedList.get(i), fieldName, i);

        return IntList.of(array);
    }

    public static LongList copyOfNonNullLongList(@Nullable List<? extends @Nullable Long> list,
            String fieldName) {
        List<? extends @Nullable Long> checkedList = mustNotBeNull(list, fieldName);

        if (checkedList.isEmpty())
            return LongList.of();

        if (checkedList instanceof LongLists.Singleton singleton)
            return singleton;

        if (checkedList instanceof LongList longList)
            return LongList.of(longList.toLongArray());

        long[] array = new long[checkedList.size()];
        for (int i = 0; i < checkedList.size(); i++)
            array[i] = mustNotContainNullElements(checkedList.get(i), fieldName, i);

        return LongList.of(array);
    }

    public static AssertionError utilityClassError(String className) {
        return new AssertionError(className + " is a utility class and cannot be instantiated");
    }

    public static <T> T mustBeSet(@Nullable T parameter, String parameterName) {
        checkState(parameter != null, "%s must be set before building.", parameterName);
        return parameter;
    }

    public static int mustBePositive(int value, String fieldName) {
        checkArgument(value > 0, "%s must be positive, was: %s", fieldName, value);
        return value;
    }
}
