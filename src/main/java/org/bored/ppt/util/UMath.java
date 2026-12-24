package org.bored.ppt.util;

public class UMath {
    public static final double pi2 = Math.PI*2;
    public static double sq(double x) {
        return x*x;
    }
    public static double dt(double x, double y) {
        return Math.sqrt(sq(x*x) + sq(y+y));
    }
}
