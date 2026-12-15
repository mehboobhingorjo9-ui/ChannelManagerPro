
package com.example.channelmanagerpro;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.database.*;
import android.database.sqlite.*;
import android.content.*;
import android.text.*;

public class MainActivity extends Activity {

    LinearLayout layout;
    DB db;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        home();
    }

    void home() {
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24,30,24,24);
        layout.setBackgroundColor(Color.rgb(245,247,251));

        TextView title = new TextView(this);
        title.setText("Channel Manager Pro");
        title.setTextSize(26);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,20,0,30);
        layout.addView(title);

        addButton("Search Channels", () -> search());
        addButton("List of Channels", () -> list());
        addButton("Add New Channel", () -> add());
        addButton("Find AdSense Account", () -> findAdsense());

        setContentView(layout);
    }

    void addButton(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(37,99,235)
            )
        );
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,12,0,12);
        layout.addView(b,p);
        b.setOnClickListener(v -> action.run());
    }

    void add() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(1);
        form.setPadding(20,20,20,20);

        EditText[] fields = new EditText[7];
        String[] hints = {
            "Channel Name",
            "Channel Logo URL",
            "Channel URL",
            "AdSense Account Name",
            "AdSense Email Address",
            "AdSense Publisher ID",
            "Additional Details"
        };

        for(int i=0;i<hints.length;i++) {
            fields[i] = new EditText(this);
            fields[i].setHint(hints[i]);
            form.addView(fields[i]);
        }

        Button save = new Button(this);
        save.setText("Save Channel");
        form.addView(save);

        Button back = new Button(this);
        back.setText("Back");
        form.addView(back);

        setContentView(form);

        save.setOnClickListener(v -> {
            String[] values = new String[7];
            for(int i=0;i<7;i++)
                values[i] = fields[i].getText().toString();

            if(values[0].trim().isEmpty()) {
                fields[0].setError("Channel name required");
                return;
            }

            db.insert(values);
            Toast.makeText(this,"Channel Saved!",
                Toast.LENGTH_SHORT).show();
            home();
        });

        back.setOnClickListener(v -> home());
    }

    void list() {
        Cursor c = db.getAll();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);

        TextView heading = new TextView(this);
        heading.setText("List of Channels");
        heading.setTextSize(24);
        box.addView(heading);

        while(c.moveToNext()) {
            final int id = c.getInt(0);
            Button b = new Button(this);
            b.setText(c.getString(1));
            box.addView(b);
            b.setOnClickListener(v -> detail(id));
        }
        c.close();

        Button back = new Button(this);
        back.setText("Back");
        box.addView(back);
        back.setOnClickListener(v -> home());

        setContentView(box);
    }

    void search() {
        searchScreen(false);
    }

    void findAdsense() {
        searchScreen(true);
    }

    void searchScreen(boolean adsOnly) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(20,20,20,20);

        EditText input = new EditText(this);
        input.setHint(adsOnly ?
            "Search AdSense details" :
            "Search any channel detail");
        box.addView(input);

        Button go = new Button(this);
        go.setText("Search");
        box.addView(go);

        Button back = new Button(this);
        back.setText("Back");
        box.addView(back);

        setContentView(box);

        go.setOnClickListener(v -> {
            String q = input.getText().toString();
            if(q.trim().isEmpty()) {
                input.setError("Enter search text");
                return;
            }
            results(q);
        });

        back.setOnClickListener(v -> home());
    }

    void results(String q) {
        Cursor c = db.search(q);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        TextView heading = new TextView(this);
        heading.setText("Search Results");
        heading.setTextSize(24);
        box.addView(heading);

        while(c.moveToNext()) {
            final int id = c.getInt(0);
            Button b = new Button(this);
            b.setText(c.getString(1));
            box.addView(b);
            b.setOnClickListener(v -> detail(id));
        }
        c.close();

        Button back = new Button(this);
        back.setText("Home");
        box.addView(back);
        back.setOnClickListener(v -> home());
        setContentView(box);
    }

    void detail(int id) {
        Cursor c = db.one(id);
        if(!c.moveToFirst()) {
            c.close();
            list();
            return;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(20,20,20,20);

        String[] labels = {
            "Channel Name","Logo URL","Channel URL",
            "AdSense Name","AdSense Email",
            "Publisher ID","Additional Details"
        };

        EditText[] fields = new EditText[7];

        for(int i=0;i<7;i++) {
            fields[i] = new EditText(this);
            fields[i].setHint(labels[i]);
            fields[i].setText(c.getString(i+1));
            box.addView(fields[i]);
        }
        c.close();

        Button update = new Button(this);
        update.setText("Update Channel");
        box.addView(update);

        Button back = new Button(this);
        back.setText("Back");
        box.addView(back);

        setContentView(box);

        update.setOnClickListener(v -> {
            String[] values = new String[7];
            for(int i=0;i<7;i++)
                values[i] = fields[i].getText().toString();

            db.update(id,values);
            Toast.makeText(this,"Updated",
                Toast.LENGTH_SHORT).show();
            list();
        });

        back.setOnClickListener(v -> list());
    }

    class DB extends SQLiteOpenHelper {

        DB(Context c) {
            super(c,"channels.db",null,1);
        }

        public void onCreate(SQLiteDatabase d) {
            d.execSQL(
                "CREATE TABLE channels ("+
                "id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "name TEXT,logo TEXT,url TEXT,"+
                "adsense TEXT,email TEXT,"+
                "publisher TEXT,notes TEXT)"
            );
        }

        public void onUpgrade(SQLiteDatabase d,int a,int b) {}

        void insert(String[] v) {
            SQLiteDatabase d = getWritableDatabase();
            android.content.ContentValues cv =
                new android.content.ContentValues();

            String[] keys = {
                "name","logo","url","adsense",
                "email","publisher","notes"
            };

            for(int i=0;i<7;i++)
                cv.put(keys[i],v[i]);

            d.insert("channels",null,cv);
        }

        Cursor getAll() {
            return getReadableDatabase().rawQuery(
                "SELECT * FROM channels ORDER BY name",null);
        }

        Cursor one(int id) {
            return getReadableDatabase().rawQuery(
                "SELECT * FROM channels WHERE id=?",
                new String[]{String.valueOf(id)});
        }

        Cursor search(String q) {
            String x = "%"+q+"%";
            return getReadableDatabase().rawQuery(
                "SELECT * FROM channels WHERE "+
                "name LIKE ? OR logo LIKE ? OR url LIKE ? "+
                "OR adsense LIKE ? OR email LIKE ? "+
                "OR publisher LIKE ? OR notes LIKE ?",
                new String[]{x,x,x,x,x,x,x});
        }

        void update(int id,String[] v) {
            android.content.ContentValues cv =
                new android.content.ContentValues();
            String[] keys = {
                "name","logo","url","adsense",
                "email","publisher","notes"
            };

            for(int i=0;i<7;i++)
                cv.put(keys[i],v[i]);

            getWritableDatabase().update(
                "channels",cv,"id=?",
                new String[]{String.valueOf(id)});
        }
    }
}
