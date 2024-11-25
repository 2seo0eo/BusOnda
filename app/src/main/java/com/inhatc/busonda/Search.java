package com.inhatc.busonda;

public class Search {

    String bStopNm;
    String bStopID;

    public Search(String bStopNm, String bStopID) {
        this.bStopNm = bStopNm;
        this.bStopID = bStopID;
    }

    public String getbStopNm() {
        return bStopNm;
    }

    public void setbStopNm(String bStopNm) {
        this.bStopNm = bStopNm;
    }

    public String getbStopID() {
        return bStopID;
    }

    public void setbStopID(String bStopID) {
        this.bStopID = bStopID;
    }
}
