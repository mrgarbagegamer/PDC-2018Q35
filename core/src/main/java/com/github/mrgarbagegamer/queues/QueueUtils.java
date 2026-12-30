package com.github.mrgarbagegamer.queues;

import static com.github.mrgarbagegamer.internal.ValidationUtils.utilityClassError;

import java.util.function.IntFunction;
import java.util.function.Supplier;

import com.github.mrgarbagegamer.internal.ExcludeFromGeneratedCoverage;
import com.google.common.collect.ImmutableList;

final class QueueUtils {

    @ExcludeFromGeneratedCoverage
    private QueueUtils() { throw utilityClassError("QueueUtils"); }

    // List creation utility methods:

    static <Q> ImmutableList<Q> newImmutableQueueList(int listSize,
            Supplier<? extends Q> elementSupplier) {
        ImmutableList.Builder<Q> builder = ImmutableList.builderWithExpectedSize(listSize);
        for (int i = 0; i < listSize; i++)
            builder.add(elementSupplier.get());
        return builder.build();
    }

    static <Q> ImmutableList<Q> newBoundedImmutableQueueList(int listSize, int queueCapacity,
            IntFunction<? extends Q> elementConstructor) {
        return newImmutableQueueList(listSize, () -> elementConstructor.apply(queueCapacity));
    }
}
