package com.gregtechceu.gtceu.utils.function;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import it.unimi.dsi.fastutil.ints.Int2FloatFunction;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

/**
 * Represents a function that accepts an int-valued argument and produces a float-valued result.
 * This is the {@code int}-to-{@code float} primitive specialization for {@link Function}.
 *
 * <p>This is a functional interface whose functional method is {@link #applyAsFloat(int)}.
 *
 * @see Function
 */
@FunctionalInterface
public interface IntToFloatFunction extends Function<Integer, Float> {

    /**
     * Applies this function to the given argument.
     *
     * @param value the function argument
     * @return the function result
     */
    float applyAsFloat(int value);

    /**
     * Applies this function to the given argument.
     *
     * @param value the function argument
     * @return the function result
     */
    default float apply(int value) {
        return applyAsFloat(value);
    }

    /**
     * {@inheritDoc}
     *
     * @deprecated Please use the corresponding type-specific method instead.
     */
    @Deprecated
    default Float apply(Integer value) {
        return this.applyAsFloat(value);
    }

    /**
     * Returns a composed function that first applies the {@code before} function to its input, and then applies this function to the
     * result. If evaluation of either function throws an exception, it is relayed to the caller of the composed function.
     *
     * @param before the function to apply before this function is applied
     * @return       a composed function that first applies the {@code before} function and then applies this function
     * @throws       NullPointerException if before is null
     *
     * @see #andThen(FloatUnaryOperator)
     */
    default Int2FloatFunction compose(IntUnaryOperator before) {
        Objects.requireNonNull(before);
        return v -> applyAsFloat(before.applyAsInt(v));
    }

    /**
     * Returns a composed function that first applies this function to its input, and then applies the {@code after} function to the
     * result. If evaluation of either function throws an exception, it is relayed to the caller of the composed function.
     *
     * @param after the function to apply after this function is applied
     * @return      a composed function that first applies this function and then applies the {@code after} function
     * @throws      NullPointerException if after is null
     *
     * @see #compose(IntUnaryOperator)
     */
    default IntToFloatFunction andThen(FloatUnaryOperator after) {
        Objects.requireNonNull(after);
        return v -> after.apply(applyAsFloat(v));
    }

    /**
     * {@return a unary operator that always returns its input argument}
     */
    static IntToFloatFunction identity() {
        return i -> i;
    }
}
