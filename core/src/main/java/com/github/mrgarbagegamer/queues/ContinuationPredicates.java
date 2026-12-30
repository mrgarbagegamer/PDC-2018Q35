package com.github.mrgarbagegamer.queues;

import static com.github.mrgarbagegamer.internal.ValidationUtils.immutableCopyOfNonNullList;
import static com.github.mrgarbagegamer.internal.ValidationUtils.mustNotBeEmpty;
import static com.github.mrgarbagegamer.internal.ValidationUtils.mustNotBeNull;
import static com.github.mrgarbagegamer.internal.ValidationUtils.utilityClassError;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import org.jctools.queues.MessagePassingQueue;

import com.github.mrgarbagegamer.SolverState;
import com.github.mrgarbagegamer.internal.ExcludeFromGeneratedCoverage;
import com.google.common.collect.ImmutableList;

final class ContinuationPredicates {

    @ExcludeFromGeneratedCoverage
    private ContinuationPredicates() { throw utilityClassError("ContinuationPredicates"); }

    static BooleanSupplier neverTerminate() { return () -> true; }

    static BooleanSupplier forGenerator(SolverState state) {
        mustNotBeNull(state, "state");

        return () -> !state.solutionFound();
    }

    // TODO: Consider swapping gtmQueues to take an ImmutableList<?> after updating callers.
    static BooleanSupplier forMonkey(SolverState state, List<?> gtmQueues) {
        mustNotBeNull(state, "state");

        // Copy the list:
        final ImmutableList<?> queuesCopy = immutableCopyOfNonNullList(gtmQueues, "gtmQueues");
        mustNotBeEmpty(queuesCopy, "gtmQueues");

        // Determine what the list is a list of:
        if (areAllElementsOfType(queuesCopy, MessagePassingQueue.class)) {
            @SuppressWarnings("unchecked")
            final var jctoolsQueues = (ImmutableList<? extends MessagePassingQueue<?>>) queuesCopy;
            return forMonkeyGenericList(state, jctoolsQueues, MessagePassingQueue::isEmpty);
        } else if (areAllElementsOfType(queuesCopy, BlockingQueue.class)) {
            @SuppressWarnings("unchecked")
            final var blockingQueues = (ImmutableList<? extends BlockingQueue<?>>) queuesCopy;
            return forMonkeyGenericList(state, blockingQueues, BlockingQueue::isEmpty);
        } else {
            throw new IllegalArgumentException(
                    "gtmQueues must be a list of either MessagePassingQueues or BlockingQueues");
        }
    }

    private static boolean areAllElementsOfType(List<?> queues, Class<?> klass) {
        mustNotBeNull(klass, "klass");
        return queues.stream().allMatch(klass::isInstance);
    }

    private static <Q> BooleanSupplier forMonkeyGenericList(SolverState state,
            ImmutableList<? extends Q> gtmQueues, Predicate<? super Q> singleQueueEmpty) {
        mustNotBeNull(singleQueueEmpty, "singleQueueEmpty");

        // We've already ensured that the list isn't empty at this point.
        return switch (gtmQueues.size()) {
            case 1 -> forMonkeyGenericSingle(state, gtmQueues.getFirst(), singleQueueEmpty);
            default -> monkeyCheck(state, createEmptyCheckForList(gtmQueues, singleQueueEmpty));
        };
    }

    private static <Q> BooleanSupplier forMonkeyGenericSingle(SolverState state, Q gtmQueue,
            Predicate<? super Q> singleQueueEmpty) {
        mustNotBeNull(singleQueueEmpty, "singleQueueEmpty");

        return monkeyCheck(state, () -> singleQueueEmpty.test(gtmQueue));
    }

    private static <Q> BooleanSupplier createEmptyCheckForList(ImmutableList<? extends Q> queues,
            Predicate<? super Q> singleQueueEmptyCheck) {
        return () -> allQueuesEmpty(queues, singleQueueEmptyCheck);
    }

    private static BooleanSupplier monkeyCheck(SolverState state, BooleanSupplier emptyCheck) {
        return () -> !state.solutionFound()
                && (!state.generationComplete() || !emptyCheck.getAsBoolean());
    }

    private static <Q> boolean allQueuesEmpty(ImmutableList<? extends Q> queues,
            Predicate<? super Q> emptyCheck) {
        for (Q queue : queues) {
            if (!emptyCheck.test(queue)) {
                return false;
            }
        }
        return true;
    }
}