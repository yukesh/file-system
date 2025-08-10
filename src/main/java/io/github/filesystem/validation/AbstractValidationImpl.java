package io.github.filesystem.validation;

import io.github.filesystem.enums.NodeType;
import io.github.filesystem.exception.IllegalFileSystemOperation;
import io.github.filesystem.exception.NotTextFileException;
import io.github.filesystem.exception.PathExistException;
import io.github.filesystem.helper.FileSystemConstants;

import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Abstract validation class for the File System Input validation.
 */
public abstract class AbstractValidationImpl implements Validation {

    public static final Predicate<String> PREDICATE_ALPHA_NUM =
            str -> !Pattern.matches(FileSystemConstants.PATTERN_ALPHA_NUMERIC, str);
    public static final Predicate<NodeType> IS_FILE = type -> NodeType.FILE == type;
    public static final Predicate<NodeType> IS_NOT_FILE = type -> NodeType.FILE != type;

    /**
     * Method to check for input predicate and throw the NotTextFileException.
     * @param aPredicate Predicate
     * @param aObj T
     * @param aMessage String
     * @param <T> T
     * @throws NotTextFileException NotTextFileException
     */
    public <T> void validateNotTextFileException(Predicate<T> aPredicate, T aObj, String aMessage) throws NotTextFileException {
        if(aPredicate.test(aObj)){
            throw new NotTextFileException(aMessage);
        }
    }

    /**
     * Method to check for input predicate and throw the PathExistException.
     * @param aPredicate Predicate
     * @param aObj T
     * @param aMessage String
     * @param <T> T
     * @throws PathExistException PathExistException
     */
    public <T> void validatePathExistsException(Predicate<T> aPredicate, T aObj, String aMessage) throws PathExistException {
        if(aPredicate.test(aObj)){
            throw new PathExistException(aMessage);
        }
    }

    /**
     * Method to check for input predicate and throw the IllegalFileSystemOperation.
     * @param aPredicate Predicate
     * @param aObj T
     * @param aMessage String
     * @param <T> T
     * @throws IllegalFileSystemOperation IllegalFileSystemOperation
     */
    public <T> void validateIllegalOperationValidation(Predicate<T> aPredicate, T aObj, String aMessage) throws IllegalFileSystemOperation {
        if(aPredicate.test(aObj)){
            throw new IllegalFileSystemOperation(aMessage);
        }
    }

}
