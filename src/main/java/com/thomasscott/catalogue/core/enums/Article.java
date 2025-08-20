package com.thomasscott.catalogue.core.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Article {
    ACCESSORY("Accessory"),
    BLAZERS("Blazers"),
    BLOUSE("Blouse"),
    BUNDI("Bundi"),
    CHINOS("Chinos"),
    CHURIDAR("Churidar"),
    CO_ORDS("Co-Ords"),
    DHOTI("Dhoti"),
    DHOTI_KURTA("Dhoti Kurta"),
    DRESS("Dress"),
    DUPATTA("Dupatta"),
    ETHNIC_PYJAMAS("Ethnic Pyjamas"),
    JACKET("Jacket"),
    JACKETS("Jackets"),
    JEANS("Jeans"),
    JOGGERS("Joggers"),
    KURTA("Kurta"),
    KURTAS("Kurtas"),
    KURTA_SETS("Kurta Sets"),
    LOUNGE_TSHIRTS("Lounge Tshirts"),
    NEHRU_JACKETS("Nehru Jackets"),
    NIGHTWEAR("Nightwear"),
    PANTS("Pants"),
    PATIALA("Patiala"),
    PYJAMAS("Pyjamas"),
    RAIN_JACKET("Rain Jacket"),
    SALWAR("Salwar"),
    SAREE("Saree"),
    SHERWANIS("Sherwanis"),
    SHIRT("Shirt"),
    SHIRTS("Shirts"),
    SHORTS("Shorts"),
    SKIRT("Skirt"),
    SUITS("Suits"),
    SWEATERS("Sweaters"),
    SWEATPANTS("Sweatpants"),
    SWEATSHIRTS("Sweatshirts"),
    TRACK_PANTS("Track Pants"),
    TROUSERS("Trousers"),
    TSHIRTS("Tshirts"),
    WAISTCOATS("Waistcoats");

    private final String label;

    Article(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Article fromLabel(String label) {
        for (Article a : Article.values()) {
            if (a.label.equalsIgnoreCase(label)) {
                return a;
            }
        }
        throw new IllegalArgumentException("Unknown article type: " + label);
    }
}

