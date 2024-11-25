package com.inhatc.busonda;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class BookmarkActivity extends AppCompatActivity {

    private String strServiceUrl, strServiceKey, strBstopId, strBstopNm;
    private StringBuilder strUrl;

    private RecyclerView recyclerView;
    private BookmarkAdapter adapter;
    private List<Bookmark> itemList;

    private FavoriteDatabase favoriteDatabase;
    private FavoriteDao favoriteDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmark);

        // Room Database 초기화
        favoriteDatabase = FavoriteDatabase.getDatabase(this);
        favoriteDao = favoriteDatabase.favoriteDao();

        recyclerView = findViewById(R.id.rviewBookmark);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // TextView 초기화
        TextView txtBstopNm = findViewById(R.id.txtBstopNm);
        TextView txtBstopId = findViewById(R.id.txtBstopId);
        TextView txtBack = findViewById(R.id.txtBack);

        // Intent로 전달된 데이터 가져오고 텍스트뷰에 출력
        strBstopId = getIntent().getStringExtra("bStopId");
        strBstopNm = getIntent().getStringExtra("bStopNm");

        txtBstopId.setText(strBstopId);
        txtBstopNm.setText(strBstopNm);

        // api 사용하여 정류장 검색
        strServiceUrl = "http://apis.data.go.kr/6280000/busStationService/getBusStationViaRouteList";
        strServiceKey = "A3hBOoa8NNd4pM1EXT%2B%2FMBg3dMHNTOmgLUArj6N8nLKDnlgVKKhDp0Jy2LjS1Ewzcp%2FtcFwwqMKikUJmNFAKFQ%3D%3D";

        strUrl = new StringBuilder("");
        strUrl.append(strServiceUrl);
        strUrl.append("?ServiceKey=" + strServiceKey);
        strUrl.append("&bstopId=" + strBstopId);
        strUrl.append("&numOfRows=20&pageNo=1");

        DownloadWebpageTask objTask = new DownloadWebpageTask();
        objTask.execute(strUrl.toString());

        // 뒤로 가기 버튼
        txtBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private class DownloadWebpageTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... urls){
            try {
                String strData = downloadUrl((String)urls[0]);
                return strData;
            } catch (IOException e){
                return "Fail download!";
            }
        }

        protected  void onPostExecute(String result) {

            String strResultCode = "";
            String strRouteId = "";
            String strRouteNo = "";

            boolean bSet_ResultCode = false;
            boolean bSet_RouteId = false;
            boolean bSet_RouteNo = false;

            itemList = new ArrayList<>();

            try {
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(true);
                XmlPullParser xpp = factory.newPullParser();

                xpp.setInput(new StringReader(result));
                int eventType = xpp.getEventType();

                while (eventType != XmlPullParser.END_DOCUMENT){
                    if(eventType == XmlPullParser.START_DOCUMENT){
                        ;
                    } else if (eventType == XmlPullParser.START_TAG) {
                        String tag_name = xpp.getName();
                        if(tag_name.equals("resultCode")) bSet_ResultCode = true;
                        if(tag_name.equals("ROUTEID")) bSet_RouteId = true;
                        if(tag_name.equals("ROUTENO")) bSet_RouteNo = true;
                    } else if (eventType == XmlPullParser.TEXT) {
                        if(bSet_ResultCode){
                            strResultCode = xpp.getText();
                            bSet_ResultCode = false;
                        }
                        if(strResultCode.equals("0")){
                            if(bSet_RouteNo) {
                                strRouteNo = xpp.getText();
                                bSet_RouteNo = false;
                                itemList.add(new Bookmark(strRouteId, strRouteNo, "출근", "퇴근"));
                            }
                            if(bSet_RouteId) {
                                strRouteId = xpp.getText();
                                bSet_RouteId = false;
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG) {
                        ;
                    }
                    eventType = xpp.next();
                }
            } catch (Exception e){
                Log.d("BookmarkActivity", e.getMessage());
            }

            // 어댑터에 초기화 및 클릭 리스너 설정
            adapter = new BookmarkAdapter(itemList);

            adapter.setOnItemClickListener((item, clickedTextView) -> {

                String routeId = item.getRouteId();
                String routeNo = item.getRouteNo();
                String bstopId = strBstopId;
                String commuteType;

                // 클릭된 TextView에 따라 commute 값을 설정하고 데이터베이스에 저장
                switch (clickedTextView) {
                    case "Commute":
                        commuteType = "출근";
                        break;
                    case "Leave":
                        commuteType = "퇴근";
                        break;
                    default:
                        commuteType = "";
                        break;
                }

                if (!commuteType.isEmpty()) {
                    Favorite favorite = new Favorite();
                    favorite.setRoute_id(routeId);
                    favorite.setBstop_nm(strBstopNm);
                    favorite.setRoute_no(routeNo);
                    favorite.setBstop_id(bstopId);
                    favorite.setCommute(commuteType);

                    // 데이터베이스에 저장 (별도의 AsyncTask 사용)
                    new InsertFavoriteTask(favoriteDao).execute(favorite);

                    // 사용자 알림
                    Toast.makeText(BookmarkActivity.this, routeNo + " : " + commuteType + "으로 저장되었습니다", Toast.LENGTH_SHORT).show();
                }
            });

            // 어댑터를 RecyclerView에 설정
            recyclerView.setAdapter(adapter);
        }

        // 데이터를 삽입하는 AsyncTask 클래스
        private class InsertFavoriteTask extends AsyncTask<Favorite, Void, Void> {
            private final FavoriteDao favoriteDao;

            InsertFavoriteTask(FavoriteDao favoriteDao) {
                this.favoriteDao = favoriteDao;
            }

            @Override
            protected Void doInBackground(Favorite... favorites) {
                favoriteDao.insertFavorite(favorites[0]);
                return null;
            }
        }

        private String downloadUrl(String myUrl) throws IOException{
            String strLine = null;
            String strPage = "";

            HttpURLConnection urlConn = null;
            try {
                URL url = new URL(myUrl);
                urlConn = (HttpURLConnection) url.openConnection();
                urlConn.setRequestMethod("GET");
                urlConn.setRequestProperty("Content-type", "application/json");

                BufferedReader bufReader;
                bufReader = new BufferedReader(new InputStreamReader(urlConn.getInputStream()));

                while ((strLine = bufReader.readLine()) != null){
                    strPage += strLine;
                }
                return strPage;
            } finally {
                urlConn.disconnect();
            }
        }
    }
}