package com.vasworks.ibedc.geopath;

import org.apache.http.Header;

import android.util.Log;

import com.loopj.android.http.TextHttpResponseHandler;

public class ResponseHandlerSkipItem extends TextHttpResponseHandler {

	public static final String LOG_TAG = "ResponseHandlerSkipItem";

	@Override
	public void onSuccess(int statusCode, Header[] headers, String response) {
		if (response != null) {
			Boolean flag = Boolean.valueOf(response);

			Log.d(LOG_TAG, "Skip Success: " + flag);
		}
	}

	@Override
	public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
		Log.d(LOG_TAG, "Skip Failure: " + responseString);
	}

}
