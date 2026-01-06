package com.rentmate.enums;

// Tracks the current status of tasks or work items like maintenance requests.
// PENDING - Submitted but not yet started
// INPROGRESS - Currently being worked on
// COMPLETED - Finished successfully
// CANCELLED - Terminated before completion

public enum ProgressStatus {
    SUBMITTED,      // Request submitted, awaiting review
    IN_PROGRESS,    // Work has started
    COMPLETED,      // Work finished
    CANCELLED       // Request cancelled
}