package org.base.advent.math;

import lombok.Getter;
import lombok.ToString;
import org.apache.commons.numbers.fraction.BigFraction;

import java.util.HashMap;
import java.util.Map;

/** Linear expression: sum(coefficient * variable) + constant. */
@Getter
@ToString
public class Expr {
    private final Map<String, BigFraction> terms = new HashMap<>();
    private BigFraction constant = BigFraction.ZERO;

    public static Expr constant(long val) {
        var e = new Expr();
        e.constant = BigFraction.of(val, 1L);
        return e;
    }

    public static Expr variable(String name) {
        var e = new Expr();
        e.terms.put(name, BigFraction.ONE);
        return e;
    }

    public Expr copy() {
        var e = new Expr();
        e.terms.putAll(this.terms);
        e.constant = this.constant;
        return e;
    }

    public Expr add(Expr expr) {
        var e = copy();
        expr.terms.forEach(e::applyTerm);
        e.constant = e.constant.add(expr.constant);
        return e;
    }

    public Expr subtract(Expr expr) {
        var e = copy();
        expr.terms.forEach((k, v) -> e.applyTerm(k, v.negate()));
        e.constant = e.constant.subtract(expr.constant);
        return e;
    }

    public Expr scale(BigFraction scale) {
        if (scale.isZero())
            return new Expr();

        var e = new Expr();
        terms.forEach((k, v) -> e.terms.put(k, v.multiply(scale)));
        e.constant = this.constant.multiply(scale);
        return e;
    }

    public Expr resolve(String var, Expr expr) {
        var coefficient = terms.get(var);
        if (coefficient == null)
            return this;

        var e = copy();
        e.terms.remove(var);
        return e.add(expr.scale(coefficient));
    }

    public void applyTerm(String var, BigFraction coefficient) {
        if (!coefficient.isZero()) {
            var next = terms.getOrDefault(var, BigFraction.ZERO).add(coefficient);
            if (next.isZero())
                terms.remove(var);
            else
                terms.put(var, next);
        }
    }
}
