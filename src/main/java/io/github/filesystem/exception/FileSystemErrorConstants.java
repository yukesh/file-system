package io.github.filesystem.exception;

/**
 * Constant class for Error Messages
 */
public class FileSystemErrorConstants {

    /**
     * Private constructor to ensure the class
     * to have only static methods as this is a helper class.
     */
    private FileSystemErrorConstants(){
        super();
    }

    public static final String MSG_BLANK_NAME = "Name is required";
    public static final String MSG_BLANK_TYPE = "Type is required";
    public static final String MSG_BLANK_PATH = "Path is required";

    public static final String MSG_INVALID_NAME = "Invalid Name ";

    public static final String MSG_DRIVE_EXISTS = "Drive already exists ";
    public static final String MSG_PATH_EXISTS = "Path already exists ";

    public static final String MSG_PATH_NOT_FOUND = "Path not found ";
    public static final String MSG_INVALID_PATH_TYPE = "Entity cannot be created under file";
    public static final String MSG_INVALID_TARGET_PATH = "Destination path cannot be file";
    public static final String MSG_INVALID_PATH_DRIVE = "Drive cannot be created inside entity ";

    public static final String MSG_NOT_TEXT_FILE = "Not a Text File ";

}
