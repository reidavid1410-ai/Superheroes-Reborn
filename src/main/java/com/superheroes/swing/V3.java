package com.superheroes.swing;

public record V3(double x, double y, double z) {
    public static final V3 ZERO = new V3(0.0, 0.0, 0.0);

    public V3 add(V3 o) {
        return new V3(x + o.x, y + o.y, z + o.z);
    }

    public V3 sub(V3 o) {
        return new V3(x - o.x, y - o.y, z - o.z);
    }

    public V3 mul(double k) {
        return new V3(x * k, y * k, z * k);
    }

    public double dot(V3 o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public double lengthSq() {
        return dot(this);
    }

    public double length() {
        return Math.sqrt(lengthSq());
    }

    public V3 normalized() {
        double len = length();
        return len < 1.0E-9 ? ZERO : mul(1.0 / len);
    }
}
