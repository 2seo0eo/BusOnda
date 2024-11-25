package com.inhatc.busonda;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FavoriteDao {
    @Insert
    void insertFavorite(Favorite favorite);

    //모든 정보 가져오기
    @Query("SELECT * FROM Favorites")
    List<Favorite> getAllFavorites();

    //특정 정류소에 해당하는 정보 가져오기
    @Query("SELECT * FROM Favorites WHERE bstop_id = :bstopId")
    List<Favorite> getFavoritesByBstopId(String bstopId);

    //출근 or 퇴근에 해당하는 정보 가져오기
    @Query("SELECT * FROM Favorites WHERE commute = :commute")
    List<Favorite> getFavoritesByCommute(String commute);

    // 특정 fav_id에 대한 데이터 삭제
    @Query("DELETE FROM Favorites WHERE fav_id = :favId")
    void deleteFavoriteById(int favId);

    // 테이블 전체 데이터 삭제
    @Query("DELETE FROM Favorites")
    void deleteAllFavorites();
}

