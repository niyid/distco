package com.vasworks.ibedc.geopath;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.os.Bundle;
import android.util.Log;
import android.util.SparseArray;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.SyncHttpClient;
import com.loopj.android.http.TextHttpResponseHandler;
import com.vasworks.ibedc.geopath.NetworkStateReceiver.NetworkStateReceiverListener;

public class CommunicationHandler implements NetworkStateReceiverListener {

	public static final String LOG_TAG = "CommunicationHandler";

	public static final String AGENT_ACTION_URL = "http://192.168.43.32:8080/ibedcw/capture/streetMapper";

	public static final String AGENT_SCHEDULE_ID_FETCH_URL = "!fetchStreetSchedule.jspx";

	public static final String AGENT_SCHEDULE_ITEM_FETCH_URL = "!listStreetSchedule.jspx";

	public static final String AGENT_SCHEDULE_ITEM_SKIP_URL = "!skipItem.jspx";

	public static final String AGENT_SCHEDULE_ITEM_LOGIN_URL = "!login.jspx";

	public static final String AGENT_SAVE_URL = "!saveStreetMapping.jspx";

	private static MainActivity mainActivity;
	
	private static Bundle savedInstanceState;

	private static AsyncHttpClient client = new SyncHttpClient();

	public static void get(String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {
		if (NetworkStatus.getInstance(mainActivity).isOnline(mainActivity)) {
			client.get(AGENT_ACTION_URL + url, params, responseHandler);
		} else {
			//TODO Persist using Reservoir/UserPreferences
			if(!params.has("timet")) {
				params.put("timet", new Date());
			}
			Long suffix = System.currentTimeMillis();
			savedInstanceState.putString("get_url_" + suffix, url);
			savedInstanceState.putSerializable("params_" + suffix, params);
			savedInstanceState.putString("handler_" + suffix, responseHandler.getClass().getName());
			mainActivity.displayAlert("You currently have no Internet access. Please confirm the status and try again.", "Error", false);
			Log.v(LOG_TAG, "No Internet connection.");
		}
	}

	public static void post(String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {
		if (NetworkStatus.getInstance(mainActivity).isOnline(mainActivity)) {
			client.post(AGENT_ACTION_URL + url, params, responseHandler);
		} else {
			//TODO Persist using Reservoir/UserPreferences
			Long suffix = System.currentTimeMillis();
			savedInstanceState.putString("post_url_" + suffix, url);
			savedInstanceState.putSerializable("params_" + suffix, params);
			savedInstanceState.putString("handler_" + suffix, responseHandler.getClass().getName());
			mainActivity.displayAlert("You currently have no Internet access. Please confirm the status and try again.", "Error", false);
			Log.v(LOG_TAG, "No Internet connection.");
		}
	}

	public void doGet(String url, RequestParams params, AsyncHttpResponseHandler responseHandler) {
		CommunicationHandler.get(url, params, responseHandler);
	}

	public void doPost(String action, RequestParams params, AsyncHttpResponseHandler responseHandler) {
		CommunicationHandler.post(action, params, responseHandler);
	}

	public CommunicationHandler(MainActivity mainActivity, Bundle savedInstanceState) {
		CommunicationHandler.mainActivity = mainActivity;
		CommunicationHandler.savedInstanceState = savedInstanceState;
	}

	public void fetchSchedule(Long userId) {
		Log.d(LOG_TAG, "fetchSchedule()");

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", String.valueOf(userId));

		TextHttpResponseHandler responseHandler = new ResponseHandlerFetchSchedule(mainActivity);

		doGet(AGENT_SCHEDULE_ID_FETCH_URL, new RequestParams(params), responseHandler);
	}

	public void skipItem(String itemId, String msg) {
		Log.d(LOG_TAG, "skipItem()");

		Map<String, String> params = new HashMap<String, String>();
		params.put("id", itemId);
		params.put("reason", msg);

		TextHttpResponseHandler responseHandler = new ResponseHandlerSkipItem();

		doGet(AGENT_SCHEDULE_ITEM_SKIP_URL, new RequestParams(params), responseHandler);
	}

	public void authenticate(String username, String password) {
		Log.d(LOG_TAG, "skipItem()");

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", username);
		params.put("pwd", password);

		TextHttpResponseHandler responseHandler = new ResponseHandlerAuthenticate(mainActivity);

		doGet(AGENT_SCHEDULE_ITEM_LOGIN_URL, new RequestParams(params), responseHandler);
	}

	public void listSchedule(Long userId, Long scheduleId) {
		Log.d(LOG_TAG, "listSchedule()");

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", String.valueOf(userId));
		params.put("scheduleId", String.valueOf(scheduleId));

		JsonHttpResponseHandler responseHandler = new ResponseHandlerListSchedule(mainActivity);

		doPost(AGENT_SCHEDULE_ITEM_FETCH_URL, new RequestParams(params), responseHandler);
	}

	public void savePoints(Long scheduleId, String id, String savedPoints, String distanceTraveled, String rangeMax, SparseArray<File> files,
			String firstPoleId, String lastPoleId, String firstTransformerId, String lastTransformerId) {
		Log.d(LOG_TAG, "savePoints()");

		RequestParams params = new RequestParams();
		params.put("scheduleId", String.valueOf(scheduleId));
		params.put("uid", "1");
		params.put("id", id);
		params.put("pnts", savedPoints);
		params.put("dst", distanceTraveled);
		params.put("rmax", rangeMax);
		if (files.size() != 0) {
			for (int i = 0; i < files.size(); i++) {
				try {
					params.put("upload[" + i + "]", files.valueAt(i));
				} catch (FileNotFoundException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		params.put("firstPoleId", firstPoleId);
		params.put("lastPoleId", lastPoleId);
		params.put("firstTransformerId", firstTransformerId);
		params.put("lastTransformerId", lastTransformerId);

		TextHttpResponseHandler responseHandler = new ResponseHandlerSavePoints(mainActivity);

		doPost(AGENT_SAVE_URL, params, responseHandler);
	}
	
	public static void sendPendingRequests() {
		List<String> urlKeys = new ArrayList<String>();
		
		for(String key : savedInstanceState.keySet()) {
			if(key.startsWith("get_url_") || key.startsWith("post_url_")) {
				urlKeys.add(key);
			}
		}
		
		String url = null;
		RequestParams params = null;
		AsyncHttpResponseHandler responseHandler = null;
		Long timeMillis;
		for(String urlKey : urlKeys) {
			timeMillis = Long.valueOf(urlKey.substring(7));
			url = savedInstanceState.getString(urlKey);
			params = (RequestParams) savedInstanceState.getSerializable("params_" + timeMillis);
			try {
				responseHandler = (AsyncHttpResponseHandler) Class.forName(savedInstanceState.getString("handler_" + timeMillis)).newInstance();
			} catch (InstantiationException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IllegalAccessException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if(responseHandler != null) {
				if(urlKey.startsWith("get_url_")) {
					get(AGENT_ACTION_URL + url, params, responseHandler);
				} else
				if(urlKey.startsWith("post_url_")) {
					post(url, params, responseHandler);
				}			
				savedInstanceState.remove(urlKey);
				savedInstanceState.remove("params_" + timeMillis);
				savedInstanceState.remove("handler_" + timeMillis);
			}
		}
	}

	@Override
	public void onNetworkAvailable() {
		if(!savedInstanceState.isEmpty()) {
			sendPendingRequests();
		}
	}

	@Override
	public void onNetworkUnavailable() {
		// TODO Auto-generated method stub
		
	}
	
}
