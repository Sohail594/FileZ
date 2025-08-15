package com.zedai.filez.model;

import java.io.File;
import java.io.Serializable;

public class SearchResult implements Serializable {
    public File file;
    public String location;

    public SearchResult(File file, String location) {
        this.file = file;
        this.location = location;
    }

    public File getFile() {
        return file;
    }

    public String getLocation() {
        return location;
    }
}
