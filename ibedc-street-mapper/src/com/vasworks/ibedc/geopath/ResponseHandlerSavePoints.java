package com.vasworks.ibedc.geopath;

import org.apache.http.Header;

import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.loopj.android.http.TextHttpResponseHandler;

public class ResponseHandlerSavePoints extends TextHttpResponseHandler {

	public static final String LOG_TAG = "ResponseHandlerSavePoints";
	
	private MainActivity mainActivity;
	
	public ResponseHandlerSavePoints(MainActivity mainActivity) {
		super();
		this.mainActivity = mainActivity;
	}
	
	@Override
	public void onSuccess(int statusCode, Header[] headers, String response) {
		if (response != null) {
			Boolean flag = Boolean.valueOf(response);

			Log.d(LOG_TAG, "Save Success: " + flag);

		}
	}

	@Override
	public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
		//TODO Save post data locally.
	}

	@Override
	public void onProgress(int bytesWritten, int totalSize) {
		Looper.prepare();
		Toast.makeText(mainActivity,

				bytesWritten + " bytes out of " + totalSize + " written.",

				Toast.LENGTH_LONG).show();
	}

}
