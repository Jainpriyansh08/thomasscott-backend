package com.thomasscott.catalogue.core.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum Brand {
    AEROPOSTALE("Aeropostale"),
    ALEXVYAN("Alexvyan"),
    ANOUK("Anouk"),
    BEBE("Bebe"),
    BUDA_JEANS("Buda Jeans"),
    DRESSBERRY("DressBerry"),
    ENCORE_BY_INVICTUS("encore by INVICTUS"),
    FCUK("FCUK"),
    FRENCH_CONNECTION("French Connection"),
    HARVARD("Harvard"),
    HERE_AND_NOW("HERE&NOW"),
    HRX_BY_HRITHIK_ROSHAN("HRX by Hrithik Roshan"),
    INVICTUS("INVICTUS"),
    KENNETH_COLE("Kenneth Cole"),
    KILLER("Killer"),
    KOOK_N_KEECH("Kook N Keech"),
    MANOJAVA("MANOJAVA"),
    MAST_AND_HARBOUR("Mast & Harbour"),
    METRONAUT("Metronaut"),
    MODA_RAPIDO("Moda Rapido"),
    MR_BOWERBIRD("Mr Bowerbird"),
    NAUTICA("Nautica"),
    ODE_BY_HOUSE_OF_PATAUDI("Ode by House of Pataudi"),
    PROVOGUE("Provogue"),
    ROADSTER("Roadster"),
    SANGRIA("Sangria"),
    SYMBOL_PREMIUM("Symbol Premium"),
    SZTORI("Sztori"),
    THE_SOULED_STORE("The Souled Store"),
    THOMASSCOTT("Thomas Scott"),
    THOMAS_SCOTT_D2C("Thomas Scott - D2C"),
    US_POLO_ASSN("U.S. Polo Assn.");

    private final String label;

    Brand(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Brand fromLabel(String label) {
        for (Brand b : Brand.values()) {
            if (b.label.equalsIgnoreCase(label)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unknown brand: " + label);
    }
}
