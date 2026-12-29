package com.github.mrgarbagegamer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatList;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import it.unimi.dsi.fastutil.shorts.ShortList;

class ClickCombinationTest {

    @Test
    void givenUpperMaskExceeding45Bits_whenConstructed_thenThrowsIAE() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ClickCombination(0L, 1L << 45));
    }

    @Test
    void givenValidUpperMask_whenConstructed_thenDoesNotThrow() {
        assertThatNoException().isThrownBy(() -> new ClickCombination(0L, (1L << 45) - 1));
    }

    @Test
    void givenNullFormat_whenFromIterable_thenThrowsNPE() {
        ShortList combination = ShortList.of();

        assertThatNullPointerException()
                .isThrownBy(() -> ClickCombination.fromIterable(null, combination));
    }

    @Test
    void givenNullIterable_whenFromIterable_thenThrowsNPE() {
        assertThatNullPointerException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.INDEX, null));
    }

    @Test
    void givenEmptyIterable_whenFromIterable_thenReturnsEmpty() {
        ShortList iterable = ShortList.of();

        ClickCombination result = ClickCombination.fromIterable(Grid.ValueFormat.INDEX, iterable);

        assertThat(result).isEqualTo(ClickCombination.EMPTY);
    }

    @Test
    void givenNullClickInBoxedIterable_whenFromIterable_thenThrowsNPE() {
        List<Short> iterable = Arrays.asList(null, (short) 1);

        assertThatNullPointerException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.INDEX, iterable));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 110})
    void givenInvalidIndexInIterable_whenFromIterable_thenThrowsIAE(short invalidIndex) {
        ShortList iterable = ShortList.of(invalidIndex);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.INDEX, iterable));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 710, 16, 64, 118})
    void givenInvalidPackedValueInIterable_whenFromIterable_thenThrowsIAE(
            short invalidPackedValue) {
        ShortList iterable = ShortList.of(invalidPackedValue);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.PACKED, iterable));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 66})
    void givenDuplicateIndexInIterable_whenFromIterable_thenThrowsIAE(short duplicateIndex) {
        ShortList iterable = ShortList.of(duplicateIndex, (short) 65, duplicateIndex);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.INDEX, iterable));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 404})
    void givenDuplicatePackedValueInIterable_whenFromIterable_thenThrowsIAE(
            short duplicatePackedValue) {
        ShortList iterable = ShortList.of(duplicatePackedValue, (short) 403, duplicatePackedValue);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromIterable(Grid.ValueFormat.PACKED, iterable));
    }

    @Test
    void givenValidIterable_whenFromIterableWithIndexFormat_thenReturnsCorrectClickCombination() {
        ShortList iterable = ShortList.of((short) 1, (short) 65, (short) 0);

        ClickCombination result = ClickCombination.fromIterable(Grid.ValueFormat.INDEX, iterable);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenValidIterable_whenFromIterableWithPackedFormat_thenReturnsCorrectClickCombination() {
        ShortList iterable = ShortList.of((short) 1, (short) 403, (short) 0);

        ClickCombination result = ClickCombination.fromIterable(Grid.ValueFormat.PACKED, iterable);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenNullFormat_whenFromArray_thenThrowsNPE() {
        short[] array = new short[1];

        assertThatNullPointerException().isThrownBy(() -> ClickCombination.fromArray(null, array));
    }

    @Test
    void givenNullArray_whenFromArray_thenThrowsNPE() {
        assertThatNullPointerException()
                .isThrownBy(() -> ClickCombination.fromArray(Grid.ValueFormat.INDEX, null));
    }

    @Test
    void givenEmptyArray_whenFromArray_thenReturnsEmpty() {
        short[] array = new short[0];

        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.INDEX, array);

        assertThat(result).isEqualTo(ClickCombination.EMPTY);
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 110})
    void givenInvalidIndexInArray_whenFromArray_thenThrowsIAE(short invalidIndex) {
        short[] array = new short[] {invalidIndex};

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromArray(Grid.ValueFormat.INDEX, array));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 710, 16, 64, 118})
    void givenInvalidPackedValueInArray_whenFromArray_thenThrowsIAE(short invalidPackedValue) {
        short[] array = new short[] {invalidPackedValue};

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromArray(Grid.ValueFormat.PACKED, array));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 66})
    void givenDuplicateIndexInArray_whenFromArray_thenThrowsIAE(short duplicateIndex) {
        short[] array = new short[] {duplicateIndex, 65, duplicateIndex};

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromArray(Grid.ValueFormat.INDEX, array));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 404})
    void givenDuplicatePackedValueInArray_whenFromArray_thenThrowsIAE(short duplicatePackedValue) {
        short[] array = new short[] {duplicatePackedValue, 403, duplicatePackedValue};

        assertThatIllegalArgumentException()
                .isThrownBy(() -> ClickCombination.fromArray(Grid.ValueFormat.PACKED, array));
    }

    @Test
    void givenValidArray_whenFromArrayWithIndexFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[] {1, 65, 0};

        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.INDEX, array);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenValidArray_whenFromArrayWithPackedFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[] {1, 403, 0};

        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.PACKED, array);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenNullFormat_whenFromArrayAndFinalClick_thenThrowsNPE() {
        short[] array = new short[1];
        short finalClick = 0;

        assertThatNullPointerException()
                .isThrownBy(() -> ClickCombination.fromArrayAndFinalClick(null, array, finalClick));
    }

    @Test
    void givenNullArray_whenFromArrayAndFinalClick_thenThrowsNPE() {
        short finalClick = 0;

        assertThatNullPointerException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, null, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 110})
    void givenInvalidIndexInArray_whenFromArrayAndFinalClick_thenThrowsIAE(short invalidIndex) {
        short[] array = new short[] {invalidIndex};
        short finalClick = 0;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 110})
    void givenInvalidIndexAsFinalClick_whenFromArrayAndFinalClick_thenThrowsIAE(
            short invalidIndex) {
        short[] array = new short[] {0};
        short finalClick = invalidIndex;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 110})
    void givenEmptyArrayAndInvalidFinalClick_whenFromArrayAndFinalClickWithIndexFormat_thenThrowsIAE(
            short invalidIndex) {
        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, new short[0], invalidIndex));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 710, 16, 64, 118})
    void givenInvalidPackedValueInArray_whenFromArrayAndFinalClick_thenThrowsIAE(
            short invalidPackedValue) {
        short[] array = new short[] {invalidPackedValue};
        short finalClick = 0;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.PACKED, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 710, 16, 64, 118})
    void givenInvalidPackedValueAsFinalClick_whenFromArrayAndFinalClick_thenThrowsIAE(
            short invalidPackedValue) {
        short[] array = new short[] {0};
        short finalClick = invalidPackedValue;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.PACKED, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {-1, 710, 16, 64, 118})
    void givenEmptyArrayAndInvalidFinalClick_whenFromArrayAndFinalClickWithPackedFormat_thenThrowsIAE(
            short invalidPackedValue) {
        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.PACKED, new short[0], invalidPackedValue));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 66})
    void givenDuplicateIndexInArray_whenFromArrayAndFinalClick_thenThrowsIAE(short duplicateIndex) {
        short[] array = new short[] {duplicateIndex, 65, duplicateIndex};
        short finalClick = 0;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 66})
    void givenDuplicateIndexAsFinalClick_whenFromArrayAndFinalClick_thenThrowsIAE(
            short duplicateIndex) {
        short[] array = new short[] {duplicateIndex, 65};
        short finalClick = duplicateIndex;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.INDEX, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 404})
    void givenDuplicatePackedValueInArray_whenFromArrayAndFinalClick_thenThrowsIAE(
            short duplicatePackedValue) {
        short[] array = new short[] {duplicatePackedValue, 403, duplicatePackedValue};
        short finalClick = 0;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.PACKED, array, finalClick));
    }

    @ParameterizedTest
    @ValueSource(shorts = {1, 404})
    void givenDuplicatePackedValueAsFinalClick_whenFromArrayAndFinalClick_thenThrowsIAE(
            short duplicatePackedValue) {
        short[] array = new short[] {duplicatePackedValue, 403};
        short finalClick = duplicatePackedValue;

        assertThatIllegalArgumentException().isThrownBy(() -> ClickCombination
                .fromArrayAndFinalClick(Grid.ValueFormat.PACKED, array, finalClick));
    }

    @Test
    void givenValidArrayAndFinalClick_whenFromArrayAndFinalClickWithIndexFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[] {0, 1};
        short finalClick = 65;

        ClickCombination result = ClickCombination.fromArrayAndFinalClick(Grid.ValueFormat.INDEX,
                array, finalClick);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenEmptyArrayAndValidFinalClick_whenFromArrayAndFinalClickWithIndexFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[0];
        short finalClick = 65;

        ClickCombination result = ClickCombination.fromArrayAndFinalClick(Grid.ValueFormat.INDEX,
                array, finalClick);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenValidArrayAndFinalClick_whenFromArrayAndFinalClickWithPackedFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[] {0, 1};
        short finalClick = 403;

        ClickCombination result = ClickCombination.fromArrayAndFinalClick(Grid.ValueFormat.PACKED,
                array, finalClick);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0b11L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    @Test
    void givenEmptyArrayAndValidFinalClick_whenFromArrayAndFinalClickWithPackedFormat_thenReturnsCorrectClickCombination() {
        short[] array = new short[0];
        short finalClick = 403;

        ClickCombination result = ClickCombination.fromArrayAndFinalClick(Grid.ValueFormat.PACKED,
                array, finalClick);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(0b10L);
        });
    }

    // General tests for boundary indices (63/64 for INDEX, 401/402 for PACKED) and the last cell
    // index (108 for INDEX, 615 for PACKED):

    @Test
    void givenBoundaryIndices_whenFromArrayWithIndexFormat_thenReturnsCorrectClickCombination() {
        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.INDEX, (short) 63,
                (short) 64);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(1L << 63);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(1L);
        });
    }

    @Test
    void givenBoundaryIndices_whenFromArrayWithPackedFormat_thenReturnsCorrectClickCombination() {
        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.PACKED, (short) 401,
                (short) 402);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(1L << 63);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(1L);
        });
    }

    @Test
    void givenLastCellIndex_whenFromArrayWithIndexFormat_thenReturnsCorrectClickCombination() {
        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.INDEX, (short) 108);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(1L << 44);
        });
    }

    @Test
    void givenLastCellIndex_whenFromArrayWithPackedFormat_thenReturnsCorrectClickCombination() {
        ClickCombination result = ClickCombination.fromArray(Grid.ValueFormat.PACKED, (short) 615);

        assertSoftly(softly -> {
            softly.assertThat(result.lowerMask()).as("check lower mask").isEqualTo(0L);
            softly.assertThat(result.upperMask()).as("check upper mask").isEqualTo(1L << 44);
        });
    }

    @Test
    void givenEmptyCombination_whenInverted_thenReturnsFullCombination() {
        ClickCombination invertedCombination = ClickCombination.EMPTY.inverted();

        assertThat(invertedCombination).isEqualTo(ClickCombination.FULL);
    }

    @Test
    void givenFullCombination_whenInverted_thenReturnsEmptyCombination() {
        ClickCombination invertedCombination = ClickCombination.FULL.inverted();

        assertThat(invertedCombination).isEqualTo(ClickCombination.EMPTY);
    }

    @Test
    void givenCombinationWithSomeClicks_whenInverted_thenReturnsCorrectInvertedCombination() {
        ClickCombination combination = new ClickCombination(0b101L, 0b100L);

        ClickCombination invertedCombination = combination.inverted();

        assertSoftly(softly -> {
            softly.assertThat(invertedCombination.lowerMask()).as("check lower mask")
                    .isEqualTo(~0b101L);
            softly.assertThat(invertedCombination.upperMask()).as("check upper mask")
                    .isEqualTo(~0b100L & ((1L << 45) - 1));
        });
    }

    @Test
    void givenEmptyCombination_whenSize_thenReturnsZero() {
        assertThat(ClickCombination.EMPTY.size()).isZero();
    }

    @Test
    void givenFullCombination_whenSize_thenReturnsNumCells() {
        assertThat(ClickCombination.FULL.size()).isEqualTo(Grid.NUM_CELLS);
    }

    @Test
    void givenCombinationWithSomeClicks_whenSize_thenReturnsCorrectCount() {
        ClickCombination combination = new ClickCombination(0b11L, 0b10L);

        assertThat(combination.size()).isEqualTo(3);
    }

    @Test
    void givenInvertedCombination_whenSize_thenReturnsNumCellsMinusOriginalCount() {
        ClickCombination combination = new ClickCombination(0b11L, 0b10L);
        ClickCombination invertedCombination = combination.inverted();

        assertThat(invertedCombination.size()).isEqualTo(Grid.NUM_CELLS - combination.size());
    }

    @Test
    void givenEmptyCombination_whenIsEmpty_thenReturnsTrue() {
        assertThat(ClickCombination.EMPTY.isEmpty()).isTrue();
    }

    @Test
    void givenFullCombination_whenIsEmpty_thenReturnsFalse() {
        assertThat(ClickCombination.FULL.isEmpty()).isFalse();
    }

    @Test
    void givenCombinationWithSomeClicksInLowerMaskOnly_whenIsEmpty_thenReturnsFalse() {
        ClickCombination combination = new ClickCombination(0b1L, 0L);

        assertThat(combination.isEmpty()).isFalse();
    }

    @Test
    void givenCombinationWithSomeClicksInUpperMaskOnly_whenIsEmpty_thenReturnsFalse() {
        ClickCombination combination = new ClickCombination(0L, 0b1L);

        assertThat(combination.isEmpty()).isFalse();
    }

    @Test
    void givenNullFormat_whenToShortList_thenThrowsNPE() {
        ClickCombination combination = new ClickCombination(0L, 0L);

        assertThatNullPointerException().isThrownBy(() -> combination.toShortList(null));
    }

    @ParameterizedTest
    @EnumSource(Grid.ValueFormat.class)
    void givenEmptyCombination_whenToShortList_thenReturnsEmptyList(Grid.ValueFormat format) {
        ShortList result = ClickCombination.EMPTY.toShortList(format);

        assertThatList(result).isEmpty();
    }

    @Test
    void givenCombinationWithSomeClicks_whenToShortListWithIndexFormat_thenReturnsCorrectList() {
        ClickCombination combination = ClickCombination.fromArray(Grid.ValueFormat.INDEX, (short) 0,
                (short) 1, (short) 65);

        ShortList result = combination.toShortList(Grid.ValueFormat.INDEX);

        assertThatList(result).containsExactly((short) 0, (short) 1, (short) 65);
    }

    @Test
    void givenCombinationWithSomeClicks_whenToShortListWithPackedFormat_thenReturnsCorrectList() {
        ClickCombination combination = ClickCombination.fromArray(Grid.ValueFormat.PACKED,
                (short) 0, (short) 1, (short) 403);

        ShortList result = combination.toShortList(Grid.ValueFormat.PACKED);

        assertThatList(result).containsExactly((short) 0, (short) 1, (short) 403);
    }

    @Test
    void givenNullFormat_whenToFormattedString_thenThrowsNPE() {
        ClickCombination combination = ClickCombination.EMPTY;

        assertThatNullPointerException().isThrownBy(() -> combination.toFormattedString(null));
    }

    @ParameterizedTest
    @EnumSource(Grid.ValueFormat.class)
    void givenEmptyCombination_whenToFormattedString_thenReturnsEmptyBrackets(
            Grid.ValueFormat format) {
        ClickCombination combination = ClickCombination.EMPTY;

        String result = combination.toFormattedString(format);

        assertThat(result).isEqualTo("[]");
    }

    @Test
    void givenNonEmptyCombination_whenToFormattedStringWithIndexFormat_thenReturnsFormattedString() {
        ClickCombination combination = ClickCombination.fromArray(Grid.ValueFormat.INDEX, (short) 0,
                (short) 1, (short) 65);

        String result = combination.toFormattedString(Grid.ValueFormat.INDEX);

        assertThat(result).isEqualTo("[000, 001, 065]");
    }

    @Test
    void givenNonEmptyCombination_whenToFormattedStringWithPackedFormat_thenReturnsFormattedString() {
        ClickCombination combination = ClickCombination.fromArray(Grid.ValueFormat.PACKED,
                (short) 0, (short) 1, (short) 403);

        String result = combination.toFormattedString(Grid.ValueFormat.PACKED);

        assertThat(result).isEqualTo("[000, 001, 403]");
    }

    // Smoke test for toString():

    @Test
    void givenNonNullCombination_whenToString_thenReturnsNonEmptyString() {
        ClickCombination combination = ClickCombination.fromArray(Grid.ValueFormat.INDEX, (short) 0,
                (short) 1, (short) 65);

        String result = combination.toString();

        assertThat(result).isNotEmpty();
    }
}
