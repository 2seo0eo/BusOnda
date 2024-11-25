package com.inhatc.busonda;

public class Bookmark {

    String routeId;
    String routeNo;
    String commute;
    String leave;

    public Bookmark(String routeId, String routeNo, String commute, String leave) {
        this.routeId = routeId;
        this.routeNo = routeNo;
        this.commute = commute;
        this.leave = leave;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public String getRouteNo() {
        return routeNo;
    }

    public void setRouteNo(String routeNo) {
        this.routeNo = routeNo;
    }

    public String getCommute() {
        return commute;
    }

    public void setCommute(String commute) {
        this.commute = commute;
    }

    public String getLeave() {
        return leave;
    }

    public void setLeave(String leave) {
        this.leave = leave;
    }
}
