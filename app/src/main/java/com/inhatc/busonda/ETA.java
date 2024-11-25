package com.inhatc.busonda;

public class ETA {

    String routeNo; //노선번호(버스번호)
    String restStopCount; //몇정거장 전 REST_STOP_COUNT
    String arrivalEstimateTime; //도착예정시간(초) ARRIVALESTIMATETIME
    String congestion; //혼잡도 CONGESTION

    public ETA(String routeNo, String restStopCount, String arrivalEstimateTime, String congestion) {
        this.routeNo = routeNo;
        this.restStopCount = restStopCount;
        this.arrivalEstimateTime = arrivalEstimateTime;
        this.congestion = congestion;
    }

    public String getRouteNo() {
        return routeNo;
    }

    public void setRouteNo(String routeNo) {
        this.routeNo = routeNo;
    }

    public String getRestStopCount() {
        return restStopCount;
    }

    public void setRestStopCount(String restStopCount) {
        this.restStopCount = restStopCount;
    }

    public String getArrivalEstimateTime() {
        return arrivalEstimateTime;
    }

    public void setArrivalEstimateTime(String arrivalEstimateTime) {
        this.arrivalEstimateTime = arrivalEstimateTime;
    }

    public String getCongestion() {
        return congestion;
    }

    public void setCongestion(String congestion) {
        this.congestion = congestion;
    }
}

