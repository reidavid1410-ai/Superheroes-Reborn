
package com.superheroes;

public class EquipmentVisuals {

    private static boolean arcReactorEquipped = false;
    private static boolean webShootersEquipped = false;

    public static void update(boolean reactor, boolean webShooters) {
        arcReactorEquipped = reactor;
        webShootersEquipped = webShooters;
    }

    public static boolean hasArcReactor() {
        return arcReactorEquipped;
    }

    public static boolean hasWebShooters() {
        return webShootersEquipped;
    }

    public static void reset() {
        arcReactorEquipped = false;
        webShootersEquipped = false;
    }
}
