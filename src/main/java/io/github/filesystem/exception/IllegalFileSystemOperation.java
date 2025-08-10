package io.github.filesystem.exception;

/**
 * Custom exception class to handle generic rule violations
 */
public class IllegalFileSystemOperation extends FileSystemException {

    public IllegalFileSystemOperation(){
        super();
    }

    public IllegalFileSystemOperation(String aMessage){
        super(aMessage);
    }

    public IllegalFileSystemOperation(Throwable aThrowable){
        super(aThrowable);
    }
}
