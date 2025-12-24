package com.rentmate.services.impl;

import java.io.File;
import java.io.FilenameFilter;

public class MyFilenameFilter implements FilenameFilter {

    File directory = new File("/Pictures");

    private String initials;

    public String getInitials() {
        return initials;
    }

    public void setInitials(String initials) {
        this.initials = initials;
    }

    public MyFilenameFilter(String initials) {
        this.initials = initials;
    }

    public MyFilenameFilter() {
    }

    @Override
    public boolean accept(File dir, String name) {
        return name.startsWith(this.getInitials());
    }
}
