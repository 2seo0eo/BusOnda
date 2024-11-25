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

public class SearchActivity extends AppCompatActivity {

    private String strServiceUrl, strServiceKey, strBstopNm;
    private StringBuilder strUrl;

    private RecyclerView recyclerView;
    private SearchAdapter adapter;
    private List<Search> itemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        TextView txtBack = findViewById(R.id.txtBack);
        TextView txtBusStopSearch = findViewById(R.id.txtBusStopSearch);
        TextView edtBusStop = findViewById(R.id.edtBusStop);

        recyclerView = findViewById(R.id.rviewSearch);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 뒤로 가기 버튼
        txtBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 검색 버튼
        txtBusStopSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // api 사용하여 정류장 검색
                strServiceUrl = "http://apis.data.go.kr/6280000/busStationService/getBusStationNmList";
                strServiceKey = "A3hBOoa8NNd4pM1EXT%2B%2FMBg3dMHNTOmgLUArj6N8nLKDnlgVKKhDp0Jy2LjS1Ewzcp%2FtcFwwqMKikUJmNFAKFQ%3D%3D";
                strBstopNm = edtBusStop.getText().toString();

                strUrl = new StringBuilder("");
                strUrl.append(strServiceUrl);
                strUrl.append("?ServiceKey=" + strServiceKey);
                strUrl.append("&bstopNm=" + strBstopNm);
                strUrl.append("&numOfRows=20&pageNo=1");

                DownloadWebpageTask objTask = new DownloadWebpageTask();
                objTask.execute(strUrl.toString());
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
            String strBstopNm = "";
            String strBstopId = "";

            boolean bSet_ResultCode = false;
            boolean bSet_BstopNm = false;
            boolean bSet_BstopId = false;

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
                        if(tag_name.equals("BSTOPNM")) bSet_BstopNm = true;
                        if(tag_name.equals("BSTOPID")) bSet_BstopId = true;
                    } else if (eventType == XmlPullParser.TEXT) {
                        if(bSet_ResultCode){
                            strResultCode = xpp.getText();
                            bSet_ResultCode = false;
                        }
                        if(strResultCode.equals("0")){
                            if(bSet_BstopNm) {
                                strBstopNm = xpp.getText();
                                bSet_BstopNm = false;
                                itemList.add(new Search(strBstopNm, strBstopId));
                            }
                            if(bSet_BstopId) {
                                strBstopId = xpp.getText();
                                bSet_BstopId = false;
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG) {
                        ;
                    }
                    eventType = xpp.next();
                }
            } catch (Exception e){
                Log.d("SearchActivity", e.getMessage());
            }

            // 어댑터 초기화 및 클릭 리스너 설정
            adapter = new SearchAdapter(itemList);

            adapter.setOnItemClickListener(item -> {
                // 클릭된 아이템 정보 가져오기
                String busStopId = item.getbStopID();
                String busStopName = item.getbStopNm();

                // 다음 액티비티로 이동하며 데이터 전달하기
                Intent intent = new Intent(SearchActivity.this, BookmarkActivity.class);
                intent.putExtra("bStopId", busStopId);
                intent.putExtra("bStopNm", busStopName);
                startActivity(intent);
            });

            // 어댑터를 RecyclerView에 설정
            recyclerView.setAdapter(adapter);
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