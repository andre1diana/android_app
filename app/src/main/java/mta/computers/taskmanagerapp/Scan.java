package mta.computers.taskmanagerapp;

import com.parse.ParseClassName;
import com.parse.ParseFile;
import com.parse.ParseGeoPoint;
import com.parse.ParseObject;
import com.parse.ParseUser;

import java.util.Date;

@ParseClassName("Scan")
public class Scan extends ParseObject {

    public static final String KEY_USER = "user";
    public static final String KEY_IMAGE = "image";
    public static final String KEY_RESULT = "result"; // "REAL" or "FAKE"
    public static final String KEY_CONFIDENCE = "confidence";
    public static final String KEY_LOCATION = "location";
    public static final String KEY_CREATED_AT = "createdAt";

    public ParseUser getUser() {
        return getParseUser(KEY_USER);
    }

    public void setUser(ParseUser user) {
        put(KEY_USER, user);
    }

    public ParseFile getImage() {
        return getParseFile(KEY_IMAGE);
    }

    public void setImage(ParseFile file) {
        put(KEY_IMAGE, file);
    }

    public String getResult() {
        return getString(KEY_RESULT);
    }

    public void setResult(String result) {
        put(KEY_RESULT, result);
    }

    public double getConfidence() {
        return getDouble(KEY_CONFIDENCE);
    }

    public void setConfidence(double confidence) {
        put(KEY_CONFIDENCE, confidence);
    }

    public ParseGeoPoint getLocation() {
        return getParseGeoPoint(KEY_LOCATION);
    }

    public void setLocation(ParseGeoPoint location) {
        put(KEY_LOCATION, location);
    }
}