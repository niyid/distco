package com.vasworks.ibedc.geopath;

import org.apache.http.Header;

import android.util.Log;

import com.loopj.android.http.TextHttpResponseHandler;

public class ResponseHandlerFetchSchedule extends TextHttpResponseHandler {
	
	public static final String LOG_TAG = "ResponseHandlerFetchSchedule";
	
	public ResponseHandlerFetchSchedule(MainActivity mainActivity) {
		super();
		this.mainActivity = mainActivity;
	}

	private MainActivity mainActivity;

	@Override
	public void onSuccess(int statusCode, Header[] headers, String response) {
		if (response != null) {
			Long scheduleId = Long.valueOf(response);

			Log.d(LOG_TAG, "ScheduleId: " + scheduleId);

			mainActivity.setScheduleId(scheduleId);
		}
	}

	@Override
	public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
		Log.d(LOG_TAG, "Fetch Failure: " + responseString);
	}
}
