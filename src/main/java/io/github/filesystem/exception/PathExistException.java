package io.github.filesystem.exception;

/**
 * Custom Exception to handle when the path already exist.
 */
public class PathExistException extends FileSystemException {

    public PathExistException(){
        super();
    }

    public PathExistException(String aMessage){
        super(aMessage);
    }

    public PathExistException(Throwable aThrowable){
        super(aThrowable);
    }

}
