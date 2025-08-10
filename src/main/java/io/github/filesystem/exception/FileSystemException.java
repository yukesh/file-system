package io.github.filesystem.exception;

/**
 * Base type Exception for File System Utility which will be extended by
 * custom child exception classes.
 */
public class FileSystemException extends Exception {

    public FileSystemException(){
        super();
    }

    public FileSystemException(String aMessage){
        super(aMessage);
    }

    public FileSystemException(Throwable aThrowable){
        super(aThrowable);
    }

}
