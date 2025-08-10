package io.github.filesystem.exception;

/**
 * Custom Exception to handle when the entity is not a text file.
 */
public class NotTextFileException extends FileSystemException {

    public NotTextFileException(){
        super();
    }

    public NotTextFileException(String aMessage){
        super(aMessage);
    }

    public NotTextFileException(Throwable aThrowable){
        super(aThrowable);
    }
}
