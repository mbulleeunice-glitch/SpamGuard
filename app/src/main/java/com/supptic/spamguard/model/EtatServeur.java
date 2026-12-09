package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class EtatServeur {
    @SerializedName("statut")
    private String statut;

    @SerializedName("status")
    private String status;

    public EtatServeur() {}

    public EtatServeur(String statut) {
        this.statut = statut;
    }

    public String getStatut() {
        return statut != null ? statut : status;
    }

    public boolean isOk() {
        String s = getStatut();
        return s != null && (s.equalsIgnoreCase("ok") || s.equalsIgnoreCase("online"));
    }
}
