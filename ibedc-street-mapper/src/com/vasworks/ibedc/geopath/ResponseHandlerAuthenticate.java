package com.vasworks.ibedc.geopath;

import org.apache.http.Header;

import android.util.Log;

import com.loopj.android.http.TextHttpResponseHandler;

public class ResponseHandlerAuthenticate extends TextHttpResponseHandler {

	public static final String LOG_TAG = "ResponseHandlerSkipItem";
	
	private MainActivity mainActivity;

	public ResponseHandlerAuthenticate(MainActivity mainActivity) {
		this.mainActivity = mainActivity;
	}

	@Override
	public void onSuccess(int statusCode, Header[] headers, String response) {
		if (response != null) {
			Long userId = Long.valueOf(response);

			Log.d(LOG_TAG, "User ID: " + userId);
			
			mainActivity.setUserId(userId);
		}
	}

	@Override
	public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
		Log.d(LOG_TAG, "Skip Failure: " + responseString);
	}

}
