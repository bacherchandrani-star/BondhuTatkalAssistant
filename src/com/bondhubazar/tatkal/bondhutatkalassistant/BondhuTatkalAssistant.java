
package com.bondhubazar.tatkal.bondhutatkalassistant;

// Android Context ব্যবহার করার জন্য
import android.content.Context;

// ফোনের ভিতরে স্থায়ীভাবে ডেটা সংরক্ষণের জন্য
import android.content.SharedPreferences;

// JSON তৈরি ও পড়ার জন্য
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

// App Inventor Annotation ব্যবহার করার জন্য
import com.google.appinventor.components.annotations.DesignerComponent;
import com.google.appinventor.components.annotations.SimpleObject;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;

// App Inventor Component ও Event ব্যবহারের জন্য
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
// Extension শনাক্ত করার মূল Annotation
import com.google.appinventor.components.annotations.Extension;

// Java List ও Map ব্যবহার করার জন্য
import java.util.ArrayList;
import java.util.HashMap;

// Rush-কে জানানো হচ্ছে এটি একটি App Inventor Extension
@Extension
@DesignerComponent(
    version = 1,
    description = "Bondhu Tatkal Assistant - Passenger Manager with Local Storage",
    category = ComponentCategory.EXTENSION,
    nonVisible = true,
    iconName = "images/extension.png"
)
@SimpleObject(external = true)
public class BondhuTatkalAssistant
    extends AndroidNonvisibleComponent {

    // সব যাত্রীর তথ্য রাখার List
    private ArrayList<HashMap<String, String>> passengers;

    // SharedPreferences-এর Object
    private SharedPreferences preferences;

    // SharedPreferences-এর ফাইলের নাম
    private static final String PREF_NAME =
        "BondhuTatkalPassengerData";

    // JSON ডেটা রাখার Key
    private static final String DATA_KEY =
        "passenger_list";

    // Extension-এর Constructor
    public BondhuTatkalAssistant(ComponentContainer container) {

        // App Inventor Form-এর সঙ্গে Extension যুক্ত করা
        super(container.$form());

        // নতুন Passenger List তৈরি করা
        passengers = new ArrayList<>();

        // Android Context থেকে SharedPreferences তৈরি
        preferences = container.$context().getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        );

        // Extension চালু হওয়ার সময় পুরোনো ডেটা লোড করা
        LoadPassengers();
    }

    // =================================================
    // ১. নতুন যাত্রী যোগ করার Function
    // =================================================

    @SimpleFunction(
        description = "Add a passenger and save automatically"
    )
    public boolean AddPassenger(
        String name,
        int age,
        String gender
    ) {

        // নাম খালি কি না পরীক্ষা
        if (name == null || name.trim().isEmpty()) {
            StorageError("Passenger name cannot be empty");
            return false;
        }

        // বয়স সঠিক কি না পরীক্ষা
        if (age < 0 || age > 120) {
            StorageError("Invalid passenger age");
            return false;
        }

        // Gender খালি কি না পরীক্ষা
        if (gender == null || gender.trim().isEmpty()) {
            StorageError("Gender cannot be empty");
            return false;
        }

        // নতুন যাত্রীর HashMap তৈরি
        HashMap<String, String> passenger =
            new HashMap<>();

        // যাত্রীর নাম সংরক্ষণ
        passenger.put("name", name.trim());

        // যাত্রীর বয়স String হিসেবে সংরক্ষণ
        passenger.put("age", String.valueOf(age));

        // যাত্রীর Gender সংরক্ষণ
        passenger.put("gender", gender.trim());

        // List-এ নতুন যাত্রী যোগ
        passengers.add(passenger);

        // সঙ্গে সঙ্গে ফোনে ডেটা Save করা
        if (!SavePassengers()) {

            // Save ব্যর্থ হলে List থেকে যাত্রী সরানো
            passengers.remove(passengers.size() - 1);

            // Function ব্যর্থ
            return false;
        }

        // যাত্রী যোগ হওয়ার Event পাঠানো
        PassengerAdded(name.trim());

        // সফল হলে True ফেরত
        return true;
    }

    // =================================================
    // ২. মোট যাত্রীর সংখ্যা জানার Function
    // =================================================

    @SimpleFunction(
        description = "Get total passenger count"
    )
    public int GetPassengerCount() {

        // List-এর মোট যাত্রীর সংখ্যা ফেরত
        return passengers.size();
    }

    // =================================================
    // ৩. যাত্রীর নাম পাওয়ার Function
    // =================================================

    @SimpleFunction(
        description = "Get passenger name by zero-based index"
    )
    public String GetPassengerName(int index) {

        // Index সঠিক কি না পরীক্ষা
        if (index < 0 || index >= passengers.size()) {
            return "";
        }

        // নির্দিষ্ট যাত্রীর নাম ফেরত
        return passengers.get(index).get("name");
    }

    // =================================================
    // ৪. যাত্রীর বয়স পাওয়ার Function
    // =================================================

    @SimpleFunction(
        description = "Get passenger age by zero-based index"
    )
    public int GetPassengerAge(int index) {

        // Index সঠিক কি না পরীক্ষা
        if (index < 0 || index >= passengers.size()) {
            return -1;
        }

        // String থেকে Integer-এ রূপান্তর করে ফেরত
        return Integer.parseInt(
            passengers.get(index).get("age")
        );
    }

    // =================================================
    // ৫. যাত্রীর Gender পাওয়ার Function
    // =================================================

    @SimpleFunction(
        description = "Get passenger gender"
    )
    public String GetPassengerGender(int index) {

        // Index সঠিক কি না পরীক্ষা
        if (index < 0 || index >= passengers.size()) {
            return "";
        }

        // Gender ফেরত
        return passengers.get(index).get("gender");
    }

    // =================================================
    // ৬. যাত্রী মুছে ফেলার Function
    // =================================================

    @SimpleFunction(
        description = "Remove passenger and update storage"
    )
    public boolean RemovePassenger(int index) {

        // Index সঠিক কি না পরীক্ষা
        if (index < 0 || index >= passengers.size()) {
            return false;
        }

        // মুছে ফেলার আগে যাত্রীর তথ্য রাখা
        HashMap<String, String> removed =
            passengers.remove(index);

        // Storage আপডেট করা
        if (!SavePassengers()) {

            // Save ব্যর্থ হলে আগের যাত্রী ফিরিয়ে আনা
            passengers.add(index, removed);
            return false;
        }

        // সফল হলে Event পাঠানো
        PassengerRemoved(index);

        return true;
    }

    // =================================================
    // ৭. সব যাত্রী মুছে ফেলার Function
    // =================================================

    @SimpleFunction(
        description = "Clear all passengers and update storage"
    )
    public boolean ClearPassengers() {

        // পুরোনো List-এর কপি রাখা
        ArrayList<HashMap<String, String>> oldPassengers =
            new ArrayList<>(passengers);

        // Passenger List খালি করা
        passengers.clear();

        // খালি List Storage-এ Save করা
        if (!SavePassengers()) {

            // Save ব্যর্থ হলে পুরোনো তথ্য ফিরিয়ে আনা
            passengers.addAll(oldPassengers);
            return false;
        }

        // সব যাত্রী মুছে যাওয়ার Event
        PassengersCleared();

        return true;
    }

    // =================================================
    // ৮. Passenger ডেটা স্থায়ীভাবে Save করা
    // =================================================

    @SimpleFunction(
        description = "Save all passengers into local storage"
    )
    public boolean SavePassengers() {

        try {

            // নতুন JSON Array তৈরি
            JSONArray jsonArray = new JSONArray();

            // প্রতিটি যাত্রীর তথ্য JSON-এ রূপান্তর
            for (HashMap<String, String> passenger : passengers) {

                // নতুন JSON Object তৈরি
                JSONObject object = new JSONObject();

                // নাম যোগ
                object.put("name", passenger.get("name"));

                // বয়স যোগ
                object.put("age", passenger.get("age"));

                // Gender যোগ
                object.put("gender", passenger.get("gender"));

                // Array-তে Object যোগ
                jsonArray.put(object);
            }

            // JSON ডেটা String-এ রূপান্তর
            String data = jsonArray.toString();

            // SharedPreferences Editor তৈরি
            SharedPreferences.Editor editor =
                preferences.edit();

            // নির্দিষ্ট Key-তে ডেটা রাখা
            editor.putString(DATA_KEY, data);

            // ফোনের Storage-এ Save করা
            boolean saved = editor.commit();

            // Save সফল হলে Event পাঠানো
            if (saved) {
                DataSaved();
            } else {
                StorageError("Could not save passenger data");
            }

            return saved;

        } catch (JSONException e) {

            // JSON Error হলে জানানো
            StorageError(e.getMessage());

            return false;
        }
    }

    // =================================================
    // ৯. Storage থেকে Passenger ডেটা Load করা
    // =================================================

    @SimpleFunction(
        description = "Load saved passengers from local storage"
    )
    public int LoadPassengers() {

        try {

            // SharedPreferences থেকে ডেটা পড়া
            String data = preferences.getString(
                DATA_KEY,
                "[]"
            );

            // String থেকে JSON Array তৈরি
            JSONArray jsonArray = new JSONArray(data);

            // নতুন List তৈরি
            ArrayList<HashMap<String, String>> loaded =
                new ArrayList<>();

            // JSON Array-এর প্রতিটি Item পড়া
            for (int i = 0; i < jsonArray.length(); i++) {

                // বর্তমান JSON Object নেওয়া
                JSONObject object = jsonArray.getJSONObject(i);

                // নতুন HashMap তৈরি
                HashMap<String, String> passenger =
                    new HashMap<>();

                // নাম পড়া
                passenger.put(
                    "name",
                    object.optString("name", "")
                );

                // বয়স পড়া
                passenger.put(
                    "age",
                    object.optString("age", "0")
                );

                // Gender পড়া
                passenger.put(
                    "gender",
                    object.optString("gender", "")
                );

                // List-এ যাত্রী যোগ
                loaded.add(passenger);
            }

            // সফলভাবে Load হলে পুরোনো List পরিবর্তন
            passengers.clear();
            passengers.addAll(loaded);

            // মোট Load হওয়া যাত্রীর সংখ্যা ফেরত
            return passengers.size();

        } catch (JSONException e) {

            // JSON পড়তে সমস্যা হলে Error Event
            StorageError(e.getMessage());

            return -1;
        }
    }

    // =================================================
    // ১০. নির্দিষ্ট যাত্রীর সব তথ্য পাওয়া
    // =================================================

    @SimpleFunction(
        description = "Get passenger details as JSON"
    )
    public String GetPassengerDetails(int index) {

        // Index সঠিক কি না পরীক্ষা
        if (index < 0 || index >= passengers.size()) {
            return "";
        }

        try {

            // নির্দিষ্ট যাত্রী নেওয়া
            HashMap<String, String> passenger =
                passengers.get(index);

            // JSON Object তৈরি
            JSONObject object = new JSONObject();

            // যাত্রীর তথ্য যোগ
            object.put("name", passenger.get("name"));
            object.put("age", passenger.get("age"));
            object.put("gender", passenger.get("gender"));

            // JSON String ফেরত
            return object.toString();

        } catch (JSONException e) {

            return "";
        }
    }

    // =================================================
    // ১১. যাত্রী যোগ হওয়ার Event
    // =================================================

    @SimpleEvent(
        description = "Triggered when passenger is added"
    )
    public void PassengerAdded(String name) {

        // App Inventor-এ Event পাঠানো
        EventDispatcher.dispatchEvent(
            this,
            "PassengerAdded",
            name
        );
    }

    // =================================================
    // ১২. যাত্রী মুছে ফেলার Event
    // =================================================

    @SimpleEvent(
        description = "Triggered when passenger is removed"
    )
    public void PassengerRemoved(int index) {

        // App Inventor-এ Event পাঠানো
        EventDispatcher.dispatchEvent(
            this,
            "PassengerRemoved",
            index
        );
    }

    // =================================================
    // ১৩. সব যাত্রী মুছে ফেলার Event
    // =================================================

    @SimpleEvent(
        description = "Triggered when all passengers are cleared"
    )
    public void PassengersCleared() {

        // App Inventor-এ Event পাঠানো
        EventDispatcher.dispatchEvent(
            this,
            "PassengersCleared"
        );
    }

    // =================================================
    // ১৪. ডেটা Save হওয়ার Event
    // =================================================

    @SimpleEvent(
        description = "Triggered when data is saved"
    )
    public void DataSaved() {

        // App Inventor-এ Event পাঠানো
        EventDispatcher.dispatchEvent(
            this,
            "DataSaved"
        );
    }

    // =================================================
    // ১৫. Storage Error Event
    // =================================================

    @SimpleEvent(
        description = "Triggered when storage error occurs"
    )
    public void StorageError(String message) {

        // App Inventor-এ Error পাঠানো
        EventDispatcher.dispatchEvent(
            this,
            "StorageError",
            message
        );
    }
}
