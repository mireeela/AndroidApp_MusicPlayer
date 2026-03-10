package com.example.madmusicplayer;

import android.Manifest;
import android.content.ContentResolver;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    Button button;
    Button button2;
    Button button3;
    Button button4;
    TextView textView_Song;
    TextView textView_Artist;
    TextView textView_Album;
    Cursor cursor;
    private static final String PREFS_NAME = "MusicPrefs";
    private static final String KEY_SONG = "lastSong";
    private static final String KEY_ARTIST = "lastArtist";
    private static final String KEY_ALBUM = "lastAlbum";

    MediaPlayer mediaPlayer;

    SeekBar seekBar;
    Handler handler;
    Runnable runnable;

    SeekBar seekBar2;
    boolean isLooping;
    int currentSongPosition = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textView_Song = findViewById(R.id.textView_Song);
        textView_Artist = findViewById(R.id.textView_Artist);
        textView_Album = findViewById(R.id.textView_Album);
        button = findViewById(R.id.button);
        button2 = findViewById(R.id.button2);
        mediaPlayer = new MediaPlayer();

        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);

        seekBar = findViewById(R.id.seekBar);
        handler = new Handler();
        seekBar2 = findViewById(R.id.seekBar2);

        isLooping = false;


        //----- request for audio -----
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_MEDIA_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_AUDIO},
                    1);
        }


        //----- get random song from memory -----
        cursor = getAllSongs();
        String lastSong = loadSavedSong();
        String lastArtist = loadSavedArtist();
        String lastAlbum = loadSavedAlbum();
        if(lastSong != null){
            textView_Song.setText(lastSong);
            textView_Artist.setText(lastArtist);
            textView_Album.setText(lastAlbum);
        }
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               /* String songName = playSong(cursor);
                if(songName != null){
                    //textView_Song.setText(songName);
                    //saveSong(songName);
                }
                playSong(cursor);*/
                Random random = new Random();
                int randomPos = random.nextInt(cursor.getCount());
                playSong(cursor, randomPos);
            }
        });

        //----- play / pause -----
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mediaPlayer == null) return;
                if(mediaPlayer.isPlaying()){
                    mediaPlayer.pause();
                }else{
                    mediaPlayer.start();
                }
            }
        });

        //----- loop -----
        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaPlayer != null) {
                    isLooping = !isLooping;
                    mediaPlayer.setLooping(isLooping);

                    if (!mediaPlayer.isPlaying()) {
                        mediaPlayer.start();
                        //mediaPlayer.setLooping(false); // stopping loop when pause clicked
                    }
                }
            }
        });


        //----- seekbar player -----
       runnable = new Runnable() {
           @Override
           public void run() {
               if(mediaPlayer != null){
                   int currentPos = mediaPlayer.getCurrentPosition();
                   seekBar.setProgress(currentPos);
                   handler.postDelayed(this, 500);
               }
           }
       };
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });


        //----- replay button -----
        button4.setOnClickListener(v -> {
            if(mediaPlayer != null){
                mediaPlayer.seekTo(0);
                if(!mediaPlayer.isPlaying()){
                    mediaPlayer.start();
                }
            }
        });


        //----- volume -----
        seekBar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar2, int progress, boolean fromUser) {
                if (mediaPlayer != null) {
                    float volume = progress / 100f;
                    mediaPlayer.setVolume(volume, volume);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar2) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar2) { }
        });






    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        handler.removeCallbacks(runnable);
        if(cursor != null) cursor.close();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    //----- get random song from memory -----
    public Cursor getAllSongs(){
        ContentResolver contentResolver = getContentResolver();
        Cursor cursor = contentResolver.query(
         MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                null,
                MediaStore.Audio.Media.IS_MUSIC + "!=0",
                null,
                null
        );
        return cursor;
    }


    String playSong(Cursor cursor, int position){
        if(cursor != null && cursor.getCount() > 0){
            /*
            Random random = new Random();
            int randomPos = random.nextInt(cursor.getCount());
            cursor.moveToPosition(randomPos);
             */
            if(position >= cursor.getCount()){
                position = 0;
            }
            cursor.moveToPosition(position);
            currentSongPosition = position;

            int titleColumn = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            String songTitle = cursor.getString(titleColumn);
            textView_Song.setText(songTitle);

            int artistColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
            String artistTitle = cursor.getString(artistColumn);
            textView_Artist.setText(artistTitle);

            int albumColumn = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
            String albumTitle = cursor.getString(albumColumn);
            textView_Album.setText(albumTitle);


            int idColumn = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
            long songId = cursor.getLong(idColumn);

            Uri songUri = Uri.withAppendedPath(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    String.valueOf(songId)

            );

            try {
                mediaPlayer.reset();
                mediaPlayer.setDataSource(this, songUri);
                mediaPlayer.prepare();

                mediaPlayer.setOnPreparedListener(mp ->{
                    seekBar.setMax(mediaPlayer.getDuration());
                    mediaPlayer.start();
                    handler.postDelayed(runnable, 0);
                });

                //----- play next song -----
                mediaPlayer.setOnCompletionListener(mp ->{
                    if(!isLooping){
                        playSong(cursor, currentSongPosition + 1);
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }

            saveSong(songTitle, artistTitle, albumTitle);

            return songTitle;
        }
        else{
            return "No songs found!";
        }
    }
    //----- save selected song -----
    void saveSong(String songName, String artistName, String albumName){
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        preferences.edit().putString(KEY_SONG, songName).apply();
        preferences.edit().putString(KEY_ARTIST, artistName).apply();
        preferences.edit().putString(KEY_ALBUM, albumName).apply();
    }
    String loadSavedSong(){
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return preferences.getString(KEY_SONG, null);
    }
    String loadSavedArtist(){
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return preferences.getString(KEY_ARTIST, null);
    }
    String loadSavedAlbum(){
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return preferences.getString(KEY_ALBUM, null);
    }








}