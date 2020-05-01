/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;

import com.digital_tectonics.eveminingtimer.BuildConfig;
import com.digital_tectonics.eveminingtimer.R;
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * RemoteConfigManager
 * TODO: Upgrade this to Kotlin
 *
 * @author Daniel Randall on 11/7/18.
 */
public class RemoteConfigManager {
	private static final String TAG = RemoteConfigManager.class.getSimpleName();
	private static RemoteConfigManager instance = null;
	private static final String ALL = "all";
	private static final Long fetchDelayMilliseconds = 10000L;
	private FirebaseRemoteConfig remoteConfigFirebase;
	private boolean success = false;

	private RemoteConfigManager() { }

	public static RemoteConfigManager getInstance() {
		if (instance == null) {
			synchronized (RemoteConfigManager.class) {
				if (instance == null) {
					instance = new RemoteConfigManager();
					instance.initialize();
				}
			}
		}
		return instance;
	}

	/**
	 * Setup Remote Config Firebase
	 */
	private void initialize() {
		remoteConfigFirebase = FirebaseRemoteConfig.getInstance();
	}

	/**
	 * Fetch the RemoteConfig file from Firebase
	 * Notes: cacheExpirationSeconds is set to cacheExpiration here, indicating the next fetch request
	 * will use fetch data from the Remote Config service, rather than cached parameter values,
	 * if cached parameter values are more than cacheExpiration seconds old.
	 *
	 * @param activity  Firebase RemoteConfig needs an active Activity
	 */
	public void fetchRemoteConfigData(Activity activity) {
		long fetchTimeout = 43200L; // this is the default that Firebase uses
		if (BuildConfig.DEBUG) {
			fetchTimeout = fetchDelayMilliseconds;
		}
		FirebaseRemoteConfigSettings configSettings;
		configSettings = new FirebaseRemoteConfigSettings.Builder().build();

		remoteConfigFirebase.setConfigSettings(configSettings);
		remoteConfigFirebase.setDefaults(R.xml.remote_config_defaults);
		remoteConfigFirebase.fetch(fetchTimeout).addOnCompleteListener(activity, new OnCompleteListener<Void>() {
			@Override
			public void onComplete(@NonNull Task<Void> task) {
				if (task.isSuccessful()) {
					// After config data is successfully fetched, it must be activated before
					// newly fetched values are returned.
					success = remoteConfigFirebase.activateFetched();
				}
				AnalyticsUtil.sendAnswersEvent("RemoteConfig", "Fetch", String.valueOf(success));
			}
		});
	}

	/**
	 * This is the most flexible way to transfer the data of the RemoteConfig
	 *
	 * @return  remoteConfigFirebase as a whole
	 */
	public FirebaseRemoteConfig getRemoteConfigFirebase() { return remoteConfigFirebase; }

	/**
	 * Due to Firebase RemoteConfig not providing a function for getInt() we created one here
	 * @param key   String from the Firebase RemoteConfig
	 * @param defaultValue  To prevent a hardcoded default value this asks for a NonNull value
	 * @return  int
	 * @exception  NumberFormatException if the build is DEBUG and the {@code String}
	 *             does not contain a parsable {@code int}.
	 */
	@SuppressWarnings("JavadocReference")
	public int getInt(String key, @NonNull int defaultValue) throws NumberFormatException {
		String var = getRemoteConfigFirebase().getString(key);
		if (var != null && !var.isEmpty()) {
			Log.d(TAG, var);
			int keyInt;
			try {
				keyInt = Integer.parseInt(var);
				return keyInt;
			} catch (NumberFormatException error){
				if (BuildConfig.DEBUG) {
					throw new NumberFormatException(error.getMessage());
				} else {
					return defaultValue;
				}
			}
		}
		return defaultValue;
	}

	public List<String> getList(String key) {
		List<String> list = new ArrayList<>();
		String remoteValue = remoteConfigFirebase.getString(key);
		if (remoteValue != null && !remoteValue.isEmpty()) {
			String[] values = remoteValue.split("[,]");
			for (String value : values) {
				if (value != null && !value.trim().isEmpty()) {
					list.add(value.trim());
				}
			}
		}
		return list;
	}

	/**
	 * Get the Boolean based off the provided key
	 *
	 * @param remoteConfigKey [String]
	 * @return  [Boolean]
	 */
	public boolean getBoolean(String remoteConfigKey) {
		return remoteConfigFirebase.getBoolean(remoteConfigKey);
	}

	/**
	 * Get the String based off the provided key
	 *
	 * @param remoteConfigKey [String]
	 * @return  [String]
	 */
	public String getString(String remoteConfigKey) {
		return remoteConfigFirebase.getString(remoteConfigKey);
	}
}