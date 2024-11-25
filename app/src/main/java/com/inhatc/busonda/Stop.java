package com.inhatc.busonda;
import java.util.List;

public class Stop {
    private String stopName;
    private List<ETA> etaList;

    public Stop(String stopName, List<ETA> etaList) {
        this.stopName = stopName;
        this.etaList = etaList;
    }

    public String getStopName() {
        return stopName;
    }

    public void setStopName(String stopName) {
        this.stopName = stopName;
    }

    public List<ETA> getEtaList() {
        return etaList;
    }

    public void setEtaList(List<ETA> etaList) {
        this.etaList = etaList;
    }
}

