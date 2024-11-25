package com.inhatc.busonda;

public class TimeComparator {

    // 시간을 비교하는 메서드
    public boolean compareTime (int startHour, int startMinute, int endHour, int endMinute, int currentHour, int currentMinute){
        // 출근 시간보다 이른지 확인
        if (currentHour < startHour || (currentHour == startHour && currentMinute < startMinute)) {
            return false; // 출근 전 시간
        }

        // 퇴근 시간보다 늦은지 확인
        if (currentHour > endHour || (currentHour == endHour && currentMinute > endMinute)) {
            return false; // 퇴근 후 시간
        }

        // 출근 시간과 퇴근 시간 사이일 경우
        return true;
    }

}
