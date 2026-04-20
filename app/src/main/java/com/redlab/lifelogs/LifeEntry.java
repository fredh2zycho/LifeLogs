package com.redlab.lifelogs;

import java.io.Serializable;

/**
 * Model representing a single Life Log entry.
 * isLocked = true  → biometric authentication required before viewing.
 */
public class LifeEntry implements Serializable {

    private long    id;
    private String  title;
    private String  body;
    private String  date;          // "yyyy-MM-dd"
    private String  mood;          // emoji e.g. "😊"
    private String  imagePath;
    private String  audioPath;
    private String  videoPath;
    private boolean isLocked;      // ← biometric lock flag
    private long    createdAt;     // epoch ms

    public LifeEntry() {
        createdAt = System.currentTimeMillis();
        isLocked  = false;
    }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public long    getId()                    { return id; }
    public void    setId(long id)             { this.id = id; }

    public String  getTitle()                 { return title; }
    public void    setTitle(String title)     { this.title = title; }

    public String  getBody()                  { return body; }
    public void    setBody(String body)       { this.body = body; }

    public String  getDate()                  { return date; }
    public void    setDate(String date)       { this.date = date; }

    public String  getMood()                  { return mood; }
    public void    setMood(String mood)       { this.mood = mood; }

    public String  getImagePath()             { return imagePath; }
    public void    setImagePath(String p)     { this.imagePath = p; }

    public String  getAudioPath()             { return audioPath; }
    public void    setAudioPath(String p)     { this.audioPath = p; }

    public String  getVideoPath()             { return videoPath; }
    public void    setVideoPath(String p)     { this.videoPath = p; }

    public boolean isLocked()                 { return isLocked; }
    public void    setLocked(boolean locked)  { this.isLocked = locked; }

    public long    getCreatedAt()             { return createdAt; }
    public void    setCreatedAt(long t)       { this.createdAt = t; }

    public boolean hasMedia() {
        return (imagePath != null && !imagePath.isEmpty())
            || (audioPath != null && !audioPath.isEmpty())
            || (videoPath != null && !videoPath.isEmpty());
    }
}
