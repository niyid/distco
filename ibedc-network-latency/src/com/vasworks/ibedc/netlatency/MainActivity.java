package com.vasworks.ibedc.netlatency;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

	public static final String LOG_TAG = "MainActivity";
	private ProgressDialog activityDialog;
	private String url = "localhost";
	private int count;
	private String str;
	private static final float MEAN_DISTANCE_FOR_UPDATES = 0.5f;
	private TextView pingResultText;
	private MyLocationListener myLocationListener = new MyLocationListener();
	private Location myLocation;
	private LocationManager locationManager;
	private static final String SERVER_SMS_RECEIVER = "+2348175787248";

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		activityDialog = new ProgressDialog(this);
		pingResultText = (TextView) findViewById(R.id.text0);

		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
		locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, MEAN_DISTANCE_FOR_UPDATES, myLocationListener);

		myLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
	}

	public void runTest(View v) {
		new RunTestTask().execute();
	}

	private class RunTestTask extends AsyncTask<Void, Void, Void> {

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			activityDialog.setMessage("Working...");
			activityDialog.show();

		}

		@Override
		protected Void doInBackground(Void... params) {
			Log.d(LOG_TAG, "RunTestTask.doInBackground()");
			try {
				Process process = null;

				if (Build.VERSION.SDK_INT <= 16) {
					// shiny APIS
					process = Runtime.getRuntime().exec("/system/bin/ping -c 20 " + url);

				} else {
					process = new ProcessBuilder().command("/system/bin/ping -c 20", url).redirectErrorStream(true).start();
				}

				BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

				StringBuffer output = new StringBuffer();
				String temp;

				while ((temp = reader.readLine()) != null)// .read(buffer)) > 0)
				{
					output.append(temp);
					count++;
				}

				reader.close();

				if (count > 0)
					str = output.toString();

				process.destroy();
			} catch (IOException e) {
				e.printStackTrace();
			}

			Log.i("PING Count", "" + count);
			Log.i("PING String", str);

			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			StringBuilder sb = new StringBuilder();
			if (myLocation != null) {
				sb.append("[");
				sb.append(Double.toString(myLocation.getLatitude()));
				sb.append(", ");
				sb.append(Double.toString(myLocation.getLongitude()));
				sb.append("]\n");
			} else {
				sb.append("[]\n");
			}
			sb.append(str.substring(str.indexOf("statistics")));
			
			pingResultText.append(sb);

			try {
				SmsManager smsManager = SmsManager.getDefault();
				smsManager.sendTextMessage(SERVER_SMS_RECEIVER, null, sb.toString(), null, null);
				Toast.makeText(getApplicationContext(), "Message Sent", Toast.LENGTH_LONG).show();
			} catch (Exception ex) {
				Toast.makeText(getApplicationContext(), ex.getMessage().toString(), Toast.LENGTH_LONG).show();
				ex.printStackTrace();
			}

			activityDialog.dismiss();
			Toast.makeText(MainActivity.this,

			"Measurement successfully completed.",

			Toast.LENGTH_LONG).show();
		}
	}

	private class MyLocationListener implements LocationListener {

		public void onLocationChanged(Location location) {
			myLocation = location;
		}

		public void onStatusChanged(String s, int i, Bundle b) {
		}

		public void onProviderDisabled(String s) {

			Toast.makeText(MainActivity.this,

			"GPS turned off.",

			Toast.LENGTH_LONG).show();

		}

		public void onProviderEnabled(String s) {

			Toast.makeText(MainActivity.this,

			"GPS turned on.",

			Toast.LENGTH_LONG).show();

		}

	}
}
