package com.vasworks.ibedc.geopath;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 * 
 * @see SystemUiHider
 */
public class MainActivity extends Activity {

	public static final String LOG_TAG = "MainActivity";

	public static final int MAX_COUNT = 100000;

	private Button skipButton;

	private Button recordButton;

	private Button clearButton;

	private Button saveButton;

	private Button continueButton;
	
	private EditText streetMaxRangeText;

	private EditText firstPoleIdText;

	private EditText lastPoleIdText;

	private EditText firstTranIdText;

	private EditText lastTranIdText;

	private ListView streetList;

	private boolean isRecording;

	private RecordingProgressDialog progressDialog;

	private ProgressDialog activityDialog;

	private LocationManager locationManager;

	private MyLocationListener myLocationListener = new MyLocationListener();

	private float MEAN_DISTANCE_FOR_UPDATES = 0.5f;

	private StringBuilder savedPoints = new StringBuilder();

	private int count = 0;

	private List<Object[]> streetSchedule = new ArrayList<Object[]>();

	private CommunicationHandler communicationHandler;
	
	private double distanceTraveled;
	
	private Location prevLocation;
	
	private Long userId = 2L;
	
	private Long scheduleId;
	
	private ImageView mImageView;
	
	public static final int REQUEST_IMAGE_CAPTURE = 1;
	
	private SparseArray<File> files = new SparseArray<File>(6);
	
	private TextView skipMsgText;
	
	private EditText skipReasonBox;
	
	private TextView finishMsgText;
	
	private LayoutInflater inflater;
	
	private View skipLayout;
	
	private View finishLayout;
	
	private AlertDialog alertDialog;

	private NetworkStateReceiver networkStateReceiver;
	
	public void dispatchTakePictureIntent(View v) {
		mImageView = (ImageView) v;
		  Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
		    // Ensure that there's a camera activity to handle the intent
		    if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
		        // Create the File where the photo should go
		        File photoFile = null;
		        try {
		            photoFile = createImageFile(v.getId());
		            files.put(v.getId(), photoFile);
		        } catch (IOException ex) {
		            // Error occurred while creating the File
		            ex.printStackTrace();
		        }
		        // Continue only if the File was successfully created
		        if (photoFile != null) {
		            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT,
		                    Uri.fromFile(photoFile));
		            takePictureIntent.putExtra("return-data", true); 
		            startActivityForResult(takePictureIntent, 2);
		        }
		    }
	}
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
	    if (requestCode == 2 && resultCode == RESULT_OK) {
	        Bitmap imageBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.no_snapshot);
	        mImageView.setImageBitmap(imageBitmap);
	        mImageView.setEnabled(false);
	    }
	    
	}
	
	private File createImageFile(int imageId) throws IOException {
	    // Create an image file name
	    File storageDir = Environment.getExternalStoragePublicDirectory(
	            Environment.DIRECTORY_PICTURES);
	    File image = File.createTempFile(
	    		String.valueOf(imageId),  /* prefix */
	        ".jpg",         /* suffix */
	        storageDir      /* directory */
	    );

	    // Save a file: path for use with ACTION_VIEW intents
	    Log.d(LOG_TAG, "file:" + image.getAbsolutePath());
	    return image;
	}
	
	private void resetCamIcons() {
		files.clear();

        Bitmap imageBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.snapshot);
    	
		// Preparing views
		inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
		
		finishLayout = inflater.inflate(R.layout.finish, (ViewGroup) findViewById(R.id.finish_layout));
        
        ImageView imageView = (ImageView) finishLayout.findViewById(R.id.firstPole);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
        
        imageView = (ImageView) finishLayout.findViewById(R.id.lastPole);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
        
        imageView = (ImageView) finishLayout.findViewById(R.id.firstTransformer);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
        
        
        imageView = (ImageView) finishLayout.findViewById(R.id.lastTransformer);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
        
        imageView = (ImageView) finishLayout.findViewById(R.id.streetBegin);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
        
        imageView = (ImageView) finishLayout.findViewById(R.id.streetEnd);
        imageView.setImageBitmap(imageBitmap);
        imageView.setEnabled(true);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_main);
	    
		communicationHandler = new CommunicationHandler(this, savedInstanceState);
		
		networkStateReceiver = new NetworkStateReceiver(this);
		
		networkStateReceiver.addListener(communicationHandler);
		this.registerReceiver(networkStateReceiver, new IntentFilter(android.net.ConnectivityManager.CONNECTIVITY_ACTION));
		
		// Preparing views
		inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
		
		skipLayout = inflater.inflate(R.layout.skip_item, (ViewGroup) findViewById(R.id.skip_item_layout));
		
		finishLayout = inflater.inflate(R.layout.finish, (ViewGroup) findViewById(R.id.finish_layout));

		// Building dialog
		
		skipButton = (Button) findViewById(R.id.button4);

		recordButton = (Button) findViewById(R.id.button0);

		clearButton = (Button) findViewById(R.id.button1);

		saveButton = (Button) findViewById(R.id.button2);
		
		continueButton = (Button) findViewById(R.id.button3);

		streetList = (ListView) findViewById(R.id.listView1);
		
		streetList.setClickable(false);

		finishMsgText = (TextView) finishLayout.findViewById(R.id.finish_msg_text);
		
		streetMaxRangeText = (EditText) finishLayout.findViewById(R.id.editTextRangeMax);
		
		firstPoleIdText = (EditText) finishLayout.findViewById(R.id.firstPoleId);
		lastPoleIdText = (EditText) finishLayout.findViewById(R.id.lastPoleId);
		firstTranIdText = (EditText) finishLayout.findViewById(R.id.firstTransformerId);
		lastTranIdText = (EditText) finishLayout.findViewById(R.id.lastTransformerId);
		
		skipMsgText = (TextView) skipLayout.findViewById(R.id.skip_msg_text);
		skipReasonBox = (EditText) skipLayout.findViewById(R.id.skip_reason_text);
		
		initServices();
//		displayLoginDialog(null, "");
		initScreen();
	}

	@Override
	protected void onPostCreate(Bundle savedInstanceState) {
		super.onPostCreate(savedInstanceState);

	}

	public void continueRecording(View v) {
		Log.d(LOG_TAG, "continueRecording()");

		isRecording = true;

		progressDialog.setMessage("Working...");
		progressDialog.setCancelable(true);
		progressDialog.setCanceledOnTouchOutside(true);
		progressDialog.show();

	}
	
	public void startRecording(View v) {
		Log.d(LOG_TAG, "startRecording()");

		isRecording = true;
		savedPoints.delete(0, savedPoints.length());
		count = 0;
		distanceTraveled = 0;
		streetMaxRangeText.setText("");
		firstPoleIdText.setText("");
		lastPoleIdText.setText("");
		firstTranIdText.setText("");
		lastTranIdText.setText("");
		//TODO Likewise for the rest of the text fields

		progressDialog.setMessage("Working...");
		progressDialog.setCancelable(true);
		progressDialog.setCanceledOnTouchOutside(true);
		progressDialog.show();

	}
	
	public void terminate() {
		isRecording = false;
		savedPoints.delete(0, savedPoints.length());
		count = 0;
		distanceTraveled = 0;

		clearButton.setVisibility(View.INVISIBLE);
		saveButton.setVisibility(View.INVISIBLE);
		continueButton.setVisibility(View.INVISIBLE);
		resetCamIcons();
		
		Toast.makeText(MainActivity.this,

		"Exercise canceled for overspeeding. Restart and maintain speed below 15 km/hour.",

		Toast.LENGTH_LONG).show();
	}

	public void clearRecording(View v) {
		Log.d(LOG_TAG, "clearRecording()");

		savedPoints.delete(0, savedPoints.length());
		count = 0;
		distanceTraveled = 0;

		clearButton.setVisibility(View.INVISIBLE);
		saveButton.setVisibility(View.INVISIBLE);
		continueButton.setVisibility(View.INVISIBLE);
		resetCamIcons();
		
		Toast.makeText(MainActivity.this,

		"Recorded data cleared.",

		Toast.LENGTH_LONG).show();
	}

	private class SaveRecordingTask extends AsyncTask<Void, Void, Void> {

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			activityDialog.setMessage("Working...");
			activityDialog.show();

		}

		@Override
		protected Void doInBackground(Void... params) {
			Log.d(LOG_TAG, "SaveRecordingTask.doInBackground()");
			communicationHandler.savePoints(scheduleId, (String) streetSchedule.get(0)[0], savedPoints.toString(), String.valueOf(distanceTraveled), streetMaxRangeText.getText().toString(), files, firstPoleIdText.getText().toString(), lastPoleIdText.getText().toString(), firstTranIdText.getText().toString(), lastTranIdText.getText().toString());

			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			savedPoints.delete(0, savedPoints.length());
			
			streetSchedule.remove(0);

			((BaseAdapter) streetList.getAdapter()).notifyDataSetChanged();

			activityDialog.dismiss();
			

			savedPoints.delete(0, savedPoints.length());
			count = 0;
			distanceTraveled = 0;

			clearButton.setVisibility(View.INVISIBLE);
			saveButton.setVisibility(View.INVISIBLE);
			continueButton.setVisibility(View.INVISIBLE);


			// TODO Save recorded points against selected street in schedule
			Toast.makeText(MainActivity.this,

			"Street features successfully saved.",

			Toast.LENGTH_LONG).show();
			
			if(streetSchedule.isEmpty()) {
				recordButton.setVisibility(View.INVISIBLE);
				skipButton.setVisibility(View.INVISIBLE);
				
				Toast.makeText(MainActivity.this,

						"Day schedule completed; no more streets to map.",

						Toast.LENGTH_LONG).show();
			}
		}
	}

	private class SkipTask extends AsyncTask<Void, Void, Void> {

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			activityDialog.setMessage("Working...");
			activityDialog.show();

		}

		@Override
		protected Void doInBackground(Void... params) {
			Log.d(LOG_TAG, "SkipTask.doInBackground()");
			communicationHandler.skipItem((String) streetSchedule.get(0)[0], skipReasonBox.getText().toString());

			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			streetSchedule.remove(0);

			((BaseAdapter) streetList.getAdapter()).notifyDataSetChanged();

			activityDialog.dismiss();


			// TODO Skip schedule item
			Toast.makeText(MainActivity.this,

			"Street skipped.",

			Toast.LENGTH_LONG).show();
			
			if(streetSchedule.isEmpty()) {
				recordButton.setVisibility(View.INVISIBLE);
				skipButton.setVisibility(View.INVISIBLE);
				
				Toast.makeText(MainActivity.this,

						"Day schedule completed; no more streets to map.",

						Toast.LENGTH_LONG).show();
			}
		}
	}

	private class FetchScheduleTask extends AsyncTask<Void, Void, Void> {

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			activityDialog.setMessage("Working...");
			activityDialog.show();

		}

		@Override
		protected Void doInBackground(Void... params) {
			Log.d(LOG_TAG, "FetchScheduleTask.doInBackground()");
			communicationHandler.fetchSchedule(userId);

			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			try {
				if (scheduleId != null) {
					new FetchScheduleItemsTask().execute();
				} else {
					recordButton.setVisibility(View.INVISIBLE);
					skipButton.setVisibility(View.INVISIBLE);
					
					Toast.makeText(MainActivity.this,

							"You have no schedule for today.",

							Toast.LENGTH_LONG).show();
				}

				Log.d(LOG_TAG, "scheduleId: " + scheduleId);
			} catch (Exception e) {
				Log.e(LOG_TAG, "Cannot set adapter: " + e);
			}

			activityDialog.dismiss();
		}
	}

	private class FetchScheduleItemsTask extends AsyncTask<Void, Void, Void> {

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			activityDialog.setMessage("Working...");
			activityDialog.show();

		}

		@Override
		protected Void doInBackground(Void... params) {
			Log.d(LOG_TAG, "FetchScheduleTask.doInBackground()");
			communicationHandler.listSchedule(userId, scheduleId);

			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			try {
				if (streetSchedule != null) {
					StreetArrayAdapter adapter = new StreetArrayAdapter(MainActivity.this, streetSchedule);
					streetList.setAdapter(adapter);
										
					if(streetSchedule.isEmpty()) {
						recordButton.setVisibility(View.INVISIBLE);
						skipButton.setVisibility(View.INVISIBLE);
						
						Toast.makeText(MainActivity.this,

								"You have completed your schedule for today.",

								Toast.LENGTH_LONG).show();
					}
				} else {
					recordButton.setVisibility(View.INVISIBLE);
					skipButton.setVisibility(View.INVISIBLE);
					
					Toast.makeText(MainActivity.this,

							"You have no schedule for today.",

							Toast.LENGTH_LONG).show();
				}

				Log.d(LOG_TAG, "Streets after init: " + streetSchedule);
			} catch (Exception e) {
				Log.e(LOG_TAG, "Cannot set adapter: " + e);
			}

			activityDialog.dismiss();
		}
	}

	public class AuthenticationTask extends AsyncTask<String, Void, String> {
		
		private String username;
		private String password;

		public AuthenticationTask(String username, String password) {
			this.username = username;
			this.password = password;
		}

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			progressDialog.setMessage("Working...");
			progressDialog.show();

		}
		
		@Override
		protected String doInBackground(String... params) {
			Log.d(LOG_TAG, "authenticate()");

			communicationHandler.authenticate(username, password);
			progressDialog.dismiss();
			
			return null;
		}

		protected void onPostExecute(String result) {
			if(userId != null) {
				initScreen();
			} else {
//				displayLoginDialog(null, "Login failed.");
			}
		}
	}

	private void initScreen() {
		Log.d(LOG_TAG, "initScreen()");
		activityDialog = new ProgressDialog(this);
		progressDialog = new RecordingProgressDialog(this);

		if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
			Log.i(LOG_TAG, "GPS not enabled.");
			showGPSDisabledAlertToUser();
		} else {
			new FetchScheduleTask().execute();
		}
	}

	private class MyLocationListener implements LocationListener {

		public void onLocationChanged(Location location) {
			Log.d(LOG_TAG, "savedPoints: " + savedPoints);
			Log.d(LOG_TAG, "isRecording: " + isRecording);

			if (isRecording && count < MAX_COUNT) {
				if(location.getSpeed() > (25.0 / 6.0)) {
					terminate();
				} else {
					if(prevLocation != null) {
						distanceTraveled += location.distanceTo(prevLocation);
						Log.i(LOG_TAG, "distanceTraveled: " + distanceTraveled);
					}
					prevLocation = location;
					Double[] d = new Double[2];
					d[0] = location.getLatitude();
					d[1] = location.getLongitude();
					if (savedPoints.length() > 0) {
						savedPoints.append("_");
					}
					savedPoints.append(d[0]);
					savedPoints.append(",");
					savedPoints.append(d[1]);

					Log.i(LOG_TAG, "savedPoints: " + savedPoints);
					count++;
				}
			}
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

	private class RecordingProgressDialog extends ProgressDialog {

		@Override
		protected void onStop() {
			// TODO Auto-generated method stub
			super.onStop();
			isRecording = false;
			clearButton.setVisibility(View.VISIBLE);
			saveButton.setVisibility(View.VISIBLE);
			continueButton.setVisibility(View.VISIBLE);
		}

		public RecordingProgressDialog(Context context) {
			super(context);
			// TODO Auto-generated constructor stub
		}

	}
	
	private void showGPSDisabledAlertToUser() {
		AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
		alertDialogBuilder.setMessage("GPS is disabled in your device. Would you like to enable it?").setCancelable(false)
				.setPositiveButton("Goto Settings Page To Enable GPS", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int id) {
						Intent callGPSSettingIntent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
						startActivity(callGPSSettingIntent);
					}
				});
		alertDialogBuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int id) {
				dialog.cancel();
			}
		});
		AlertDialog alert = alertDialogBuilder.create();
		alert.show();
	}

	private void initServices() {
		Log.i(LOG_TAG, "Initializing location service...");

		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
		locationManager.requestLocationUpdates(

		LocationManager.GPS_PROVIDER,

		0,

		MEAN_DISTANCE_FOR_UPDATES,

		myLocationListener

		);
	}

	void displayAlert(String message, String messageTitle, final boolean exit) {
		Builder alertDialog = new AlertDialog.Builder(this).setTitle(messageTitle).setPositiveButton(android.R.string.ok,
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int arg1) {
						if (exit) {
							finish();
						} else {
							dialog.cancel();
						}
					}
				});
		alertDialog.setMessage(message).show();
	}

	public ListView getStreetList() {
		return streetList;
	}

	public StringBuilder getSavedPoints() {
		return savedPoints;
	}
	

	public double getDistanceTraveled() {
		return distanceTraveled;
	}
	
	public String getMaxStreetNumber() {
		return ((EditText) findViewById(R.id.editTextRangeMax)).getText().toString();
	}

	public void setStreetSchedule(List<Object[]> streetSchedule) {
		this.streetSchedule = streetSchedule;
	}
	
	public List<Object[]> getStreetSchedule() {
		return this.streetSchedule;
	}

	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
	}
	
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	
	private class StreetArrayAdapter extends ArrayAdapter<Object[]> {
		private final Context context;
		private final List<Object[]> values;

		public StreetArrayAdapter(Context context, List<Object[]> streetSchedule) {
			super(context, R.layout.street_list_layout, streetSchedule);
			this.context = context;
			this.values = streetSchedule;
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			
			View rowView = null;
			if(position == 0) {
				rowView = inflater.inflate(R.layout.street_list_layout_top, parent, false);					
			} else {
				rowView = inflater.inflate(R.layout.street_list_layout, parent, false);
			}
			TextView textView = (TextView) rowView.findViewById(android.R.id.text2);
			textView.setText((CharSequence) values.get(position)[1]);
			Log.d(LOG_TAG, values.get(position)[0] + "=>" + values.get(position)[1]);
	
			return rowView;
		}
	}

	public void displaySkipDialog(final View v) {

		// Building dialog
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(skipLayout);
		builder.setTitle("Skip Schedule Item");
		builder.setNeutralButton("Save", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				if (validate(skipReasonBox.getText().toString())) {
					new SkipTask().execute();
					dialog.dismiss();
				}
			}

			private boolean validate(String username) {
				boolean flag1 = username != null && !username.isEmpty();

				if (!flag1) {
					skipMsgText.setText("'Skip Reason' is required.");
					return false;
				}

				return true;
			}
		});
		AlertDialog dialog = builder.create();
		dialog.show();
	}
	
	public void displayFinishDialog(final View v) {
		final AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(finishLayout);
		builder.setTitle("Complete Capture");
		builder.setNeutralButton("Save", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				if (validate()) {
					new SaveRecordingTask().execute();
					resetCamIcons();
					dialog.dismiss();
				} else {
					if(!alertDialog.isShowing()) {
						alertDialog = builder.create();
						alertDialog.show();
					}
				}
			}
			
			private boolean validate() {
				boolean flag1 = streetMaxRangeText.getText().toString().isEmpty();
				
				boolean flag2 = firstPoleIdText.getText().toString().isEmpty();
				
				boolean flag3 = lastPoleIdText.getText().toString().isEmpty();
				
				boolean flag4 = firstTranIdText.getText().toString().isEmpty();
				
				boolean flag5 = lastTranIdText.getText().toString().isEmpty();
				
				boolean flag6 = !validatePoleFormat(firstPoleIdText.getText().toString());
				
				boolean flag7 = !validatePoleFormat(lastPoleIdText.getText().toString());
						
				boolean flag8 = !validateTransformerFormat(firstTranIdText.getText().toString());
			
				boolean flag9 = !validateTransformerFormat(lastTranIdText.getText().toString());
				
				boolean flag10 = !(firstPoleIdText.getText().toString().length() > 3 && lastPoleIdText.getText().toString().length() > 3 && firstPoleIdText.getText().toString().substring(0, 3).equals(lastPoleIdText.getText().toString().substring(0, 3)));
				
				boolean flag11 = !(firstTranIdText.getText().toString().length() > 1 && lastTranIdText.getText().toString().length() > 1 && firstTranIdText.getText().toString().substring(0, 1).equals(lastTranIdText.getText().toString().substring(0, 1)));
				
				if(flag1) {
					finishMsgText.setText("You must enter a maximum street number to complete this exercise.");
					Log.d(LOG_TAG, "You must enter a maximum street number to complete this exercise.");
					return false;
				}
				if(flag2) {
					finishMsgText.setText("You must enter a First Pole.");
					Log.d(LOG_TAG, "You must enter a First Pole.");
					return false;
				}
				if(flag3) {
					finishMsgText.setText("You must enter a Last Pole.");
					finishMsgText.setText("You must enter a Last Pole.");
					return false;
				}
				if(flag4) {
					finishMsgText.setText("You must enter a First Transformer.");
					Log.d(LOG_TAG, "You must enter a First Transformer.");
					return false;
				}
				if(flag5) {
					finishMsgText.setText("You must enter a Last Transformer.");
					Log.d(LOG_TAG, "You must enter a Last Transformer.");
					return false;
				}
				if(flag6) {
					finishMsgText.setText("Wrong format for First Pole.");
					Log.d(LOG_TAG, "Wrong format for First Pole.");
					return false;
				}
				if(flag7) {
					finishMsgText.setText("Wrong format for Last Pole.");
					Log.d(LOG_TAG, "Wrong format for Last Pole.");
					return false;
				}	
				if(flag8) {
					finishMsgText.setText("Wrong format for First Transformer.");
					Log.d(LOG_TAG, "Wrong format for First Transformer.");
					return false;
				}
				if(flag9) {
					finishMsgText.setText("Wrong format for Last Transformer.");
					Log.d(LOG_TAG, "Wrong format for Last Transformer.");
					return false;
				}
				if(flag10) {
					finishMsgText.setText("Pole prefixes do not match.");
					Log.d(LOG_TAG, "Pole prefixes do not match.");
					return false;
				}
				if(flag11) {
					finishMsgText.setText("Transformer prefixes do not match.");
					Log.d(LOG_TAG, "Transformer prefixes do not match.");
					return false;
				}
				
				return true;
			}
			
			private boolean validatePoleFormat(String poleId) {
				return poleId.matches("[a-zA-Z]{2}[0-9]-[0-9]{4}");
			}
			
			private boolean validateTransformerFormat(String transId) {
				return transId.matches("[a-zA-Z][0-9]{6}");
			}
		});
		alertDialog = builder.create();
		alertDialog.show();
	}

	public void displayLoginDialog(final View v, final String message) {
		// Preparing views
		LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
		View layout = inflater.inflate(R.layout.login, (ViewGroup) findViewById(R.id.login_layout));
		// layout_root should be the name of the "top-level" layout node in the
		// dialog_layout.xml file.
		final TextView msgText = (TextView) layout.findViewById(R.id.login_msg_text);
		final EditText usernameBox = (EditText) layout.findViewById(R.id.username_text);
		final EditText passwordBox = (EditText) layout.findViewById(R.id.password_text);

		if (message != null) {
			msgText.setText(message);
		}
		// Building dialog
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(layout);
		builder.setTitle("Authentication");
		builder.setNeutralButton("Login", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				if (validate(usernameBox.getText().toString(), passwordBox.getText().toString(), msgText)) {
					new AuthenticationTask(usernameBox.getText().toString(), passwordBox.getText()
							.toString()).execute();
					dialog.dismiss();
				}
			}

			private boolean validate(String username, String password, TextView msgText) {
				boolean flag1 = username != null && !username.isEmpty();
				boolean flag2 = password != null && !password.isEmpty();

				if (!flag1) {
					msgText.setText("'Username' is required.");
					return false;
				}
				if (!flag2) {
					msgText.setText("'Password' is required.");
					return false;
				}

				return true;
			}
		});
		AlertDialog dialog = builder.create();
		dialog.show();
	}
}
