package com.github.mrgarbagegamer.queues;

import static com.github.mrgarbagegamer.internal.ValidationUtils.immutableCopyOfNonNullList;
import static com.google.common.collect.ImmutableList.toImmutableList;

import java.util.List;

import com.github.mrgarbagegamer.WorkBatch;
import com.google.common.collect.ImmutableList;

interface QueueWrapper<Q> {
    Q unwrap();

    // TODO: Change wrappers to be an ImmutableList<? extends QueueWrapper<? extends Q>> and replace
    // the defensive copy with a simple null-check after updating QueueGroup.
    static <Q> ImmutableList<Q> unwrapList(List<? extends QueueWrapper<? extends Q>> wrappers) {
        return immutableCopyOfNonNullList(wrappers, "wrappers").stream().map(QueueWrapper::unwrap)
                .collect(toImmutableList());
    }

    boolean offer(WorkBatch batch);

    int size();

    boolean isEmpty();

    AccessMode accessMode();

    Boundedness boundedness();

    int capacity();

    enum AccessMode {
        MPMC(true, true), MPSC(true, false), SPMC(false, true), SPSC(false, false);

        private final boolean multiProducer;
        private final boolean multiConsumer;

        private AccessMode(boolean multiProducer, boolean multiConsumer) {
            this.multiProducer = multiProducer;
            this.multiConsumer = multiConsumer;
        }

        final boolean isMultiProducer() { return multiProducer; }

        final boolean isMultiConsumer() { return multiConsumer; }

        final boolean isSingleProducer() { return !multiProducer; }

        final boolean isSingleConsumer() { return !multiConsumer; }
    }

    enum Boundedness {
        BOUNDED, UNBOUNDED;

        final boolean isBounded() { return this == BOUNDED; }
    }
}
