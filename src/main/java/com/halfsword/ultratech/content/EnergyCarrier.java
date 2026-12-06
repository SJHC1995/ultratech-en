package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

/**
 * Internal energy carriers used by balance tooling. IEU never replaces the
 * player-facing SU, steam, FE, or FloPS labels.
 */
public enum EnergyCarrier {
    FE("fe", "FE", BigInteger.ONE),
    SU("su", "SU", BigInteger.valueOf(4L)),
    LOW_PRESSURE_STEAM("low_pressure_steam", "mB low-pressure steam", BigInteger.valueOf(8L)),
    HIGH_PRESSURE_STEAM("high_pressure_steam", "mB high-pressure steam", BigInteger.valueOf(32L)),
    THERMAL_FLUID("thermal_fluid", "mB thermal fluid", BigInteger.valueOf(4L)),
    CHEMICAL_FUEL("chemical_fuel", "mB chemical fuel", BigInteger.valueOf(40L)),
    NUCLEAR_FUEL("nuclear_fuel", "nuclear fuel unit", BigInteger.valueOf(1_000_000L)),
    FUSION_FUEL("fusion_fuel", "fusion fuel unit", BigInteger.valueOf(20_000_000L));

    public static final List<EnergyCarrier> VALUES = List.of(values());

    private final String id;
    private final String displayUnit;
    private final BigInteger ieuPerUnit;

    EnergyCarrier(String id, String displayUnit, BigInteger ieuPerUnit) {
        this.id = id;
        this.displayUnit = displayUnit;
        this.ieuPerUnit = ieuPerUnit;
    }

    public String id() {
        return id;
    }

    public String displayUnit() {
        return displayUnit;
    }

    public BigInteger ieuPerUnit() {
        return ieuPerUnit;
    }

    public BigInteger toIeu(BigInteger units) {
        return units == null || units.signum() <= 0 ? BigInteger.ZERO : units.multiply(ieuPerUnit);
    }
}
