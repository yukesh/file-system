package io.github.filesystem.helper;

/**
 * Constant class
 */
public class FileSystemConstants {

    /**
     * Private constructor to ensure the class
     * to have only static methods as this is a helper class.
     */
    private FileSystemConstants(){
        super();
    }

    public static final String PATH_SEPARATOR = "\\";
    public static final String PATTERN_PATH_SEPARATOR = "\\\\";

    public static final String PATTERN_ALPHA_NUMERIC = "^[a-zA-Z0-9]+$";

}
