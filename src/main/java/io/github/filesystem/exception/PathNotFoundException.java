package io.github.filesystem.exception;

/**
 * Custom Exception to handle when the path is not found.
 */
public class PathNotFoundException extends FileSystemException {

    public PathNotFoundException(){
        super();
    }

    public PathNotFoundException(String aMessage){
        super(aMessage);
    }

    public PathNotFoundException(Throwable aThrowable){
        super(aThrowable);
    }

}
