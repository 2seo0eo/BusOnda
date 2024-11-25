package com.inhatc.busonda;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Favorites")
public class Favorite {
    @PrimaryKey(autoGenerate = true)
    private int fav_id;

    private String bstop_id;

    private  String bstop_nm; // 수정

    private String route_id;
    private String route_no;
    private String commute;

    //수정
    public String getBstop_nm() {
        return bstop_nm;
    }

    public void setBstop_nm(String bstop_nm) {
        this.bstop_nm = bstop_nm;
    }

    public int getFav_id() {
        return fav_id;
    }

    public void setFav_id(int fav_id) {
        this.fav_id = fav_id;
    }

    public String getBstop_id() {
        return bstop_id;
    }

    public void setBstop_id(String bstop_id) {
        this.bstop_id = bstop_id;
    }

    public String getRoute_id() {
        return route_id;
    }

    public void setRoute_id(String route_id) {
        this.route_id = route_id;
    }

    public String getRoute_no() {
        return route_no;
    }

    public void setRoute_no(String route_no) {
        this.route_no = route_no;
    }

    public String getCommute() {
        return commute;
    }

    public void setCommute(String commute) {
        this.commute = commute;
    }

}
