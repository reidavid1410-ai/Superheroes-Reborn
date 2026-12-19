package com.superheroes.swing;

public final class PendulumPhysics {
    public static final double GRAVITY = 0.08;
    public static final double ROPE_DRAG = 0.9985;
    public static final double STEER_ACCEL = 0.028;
    public static final double MAX_SPEED = 3.0;
    public static final double TAUT_EPS = 0.05;
    public static final int SUBSTEPS = 4;
    public static final double GLIDE_H_DRAG = 0.994;
    public static final double GLIDE_V_DRAG = 0.998;
    public static final double GLIDE_AIR_CONTROL = 0.02;

    private PendulumPhysics() {
    }

    public record Step(V3 move, V3 velocity, boolean taut) {
    }

    public static Step swingStep(
            V3 center, V3 velocity, V3 anchor,
            double ropeLength, V3 desiredDir
    ) {
        V3 p = center;
        V3 v = velocity;
        boolean taut = false;
        double dt = 1.0 / SUBSTEPS;
        double drag = Math.pow(ROPE_DRAG, dt);

        for (int i = 0; i < SUBSTEPS; i++) {
            V3 toPlayer = p.sub(anchor);
            double dist = toPlayer.length();
            V3 radial = dist > 1.0E-6
                    ? toPlayer.mul(1.0 / dist)
                    : new V3(0.0, -1.0, 0.0);
            boolean tight = dist >= ropeLength - TAUT_EPS;

            V3 steer = V3.ZERO;
            if (desiredDir.lengthSq() > 1.0E-8) {
                V3 d = desiredDir;
                if (tight) {
                    d = d.sub(radial.mul(d.dot(radial)));
                }
                steer = d.mul(STEER_ACCEL);
            }

            v = v.add(
                    new V3(0.0, -GRAVITY, 0.0)
                            .add(steer).mul(dt)
            ).mul(drag);
            v = clampSpeed(v, MAX_SPEED);

            if (tight) {
                double vr = v.dot(radial);
                if (vr > 0.0) {
                    v = v.sub(radial.mul(vr));
                }

                double speed = v.length();
                V3 next = p.add(v.mul(dt));
                double nextDist = next.sub(anchor).length();

                if (nextDist > ropeLength && speed > 1.0E-9) {
                    V3 proj = anchor.add(
                            next.sub(anchor).mul(ropeLength / nextDist)
                    );
                    V3 rNew = proj.sub(anchor).mul(1.0 / ropeLength);
                    double vr2 = v.dot(rNew);
                    V3 vAfter = vr2 > 0.0
                            ? v.sub(rNew.mul(vr2))
                            : v;
                    double sa = vAfter.length();

                    if (sa > 1.0E-9) {
                        vAfter = vAfter.mul(speed / sa);
                    }

                    p = proj;
                    v = vAfter;
                } else {
                    p = next;
                }

                taut = true;
            } else {
                V3 next = p.add(v.mul(dt));
                double nextDist = next.sub(anchor).length();

                if (nextDist <= ropeLength) {
                    p = next;
                    taut = false;
                } else {
                    double t = segmentSphere(
                            p, v.mul(dt), anchor, ropeLength
                    );
                    V3 hit = p.add(v.mul(dt * t));
                    V3 rHit = hit.sub(anchor).normalized();
                    double vr = v.dot(rHit);

                    if (vr > 0.0) {
                        v = v.sub(rHit.mul(vr));
                    }

                    p = hit;
                    taut = true;
                }
            }
        }

        return new Step(p.sub(center), v, taut);
    }

    public static Step glideStep(V3 velocity, V3 desiredDir) {
        V3 v = velocity
                .add(new V3(0.0, -GRAVITY, 0.0))
                .add(desiredDir.mul(GLIDE_AIR_CONTROL));

        v = new V3(
                v.x() * GLIDE_H_DRAG,
                v.y() * GLIDE_V_DRAG,
                v.z() * GLIDE_H_DRAG
        );

        v = clampSpeed(v, MAX_SPEED);
        return new Step(v, v, false);
    }

    private static V3 clampSpeed(V3 v, double max) {
        double len = v.length();
        return len > max ? v.mul(max / len) : v;
    }

    static double segmentSphere(V3 p, V3 d, V3 c, double r) {
        V3 f = p.sub(c);
        double a = d.dot(d);

        if (a < 1.0E-12) {
            return 0.0;
        }

        double b = 2.0 * f.dot(d);
        double cc = f.dot(f) - r * r;
        double disc = b * b - 4.0 * a * cc;

        if (disc < 0.0) {
            return 1.0;
        }

        double t = (-b + Math.sqrt(disc)) / (2.0 * a);
        return Math.max(0.0, Math.min(1.0, t));
    }
}
