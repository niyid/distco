package com.vasworks.ibedc.geopath;

import java.util.ArrayList;
import java.util.List;

import org.apache.http.Header;
import org.json.JSONArray;
import org.json.JSONException;

import android.util.Log;

import com.loopj.android.http.JsonHttpResponseHandler;

public class ResponseHandlerListSchedule extends JsonHttpResponseHandler {
	
	public static final String LOG_TAG = "ResponseHandlerListSchedule";
	
	private MainActivity mainActivity;
	
	public ResponseHandlerListSchedule(MainActivity mainActivity) {
		super();
		this.mainActivity = mainActivity;
	}
	
	@Override
	public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
		if (response != null) {
			List<Object[]> streetList = new ArrayList<Object[]>();
			
			String[] kvPair = null;
			JSONArray kvPairArray = null;
			for(int i = 0; i < response.length(); i++) {
				try {
					kvPairArray = response.getJSONArray(i);
					kvPair = new String[2];
					kvPair[0] = kvPairArray.getString(0);
					kvPair[1] = kvPairArray.getString(1);
					streetList.add(kvPair);
				} catch (JSONException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

			Log.d(LOG_TAG, "StreetList: " + response.toString());

			mainActivity.setStreetSchedule(streetList);
		}
	}

	@Override
	public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
		// TODO Auto-generated method stub
		super.onFailure(statusCode, headers, responseString, throwable);
	}
}
