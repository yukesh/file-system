package io.github.filesystem.validation;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.exception.FileSystemException;

/**
 *
 */
public interface Validation {

    /**
     * Validate the input param such Type, Name & Path for the creation entity scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     *
     * @param aFileSystem FileSystem
     * @param aType NodeType
     * @param aName String
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    public void validateCreate(FileSystem aFileSystem, NodeType aType, String aName, String aPath) throws FileSystemException;

    /**
     * Validate the input Path for the delete entity scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    public void validateDelete(FileSystem aFileSystem, String aPath) throws FileSystemException;

    /**
     * Validate the input SourcePath & DestinationPath for the move scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aSourcePath String
     * @param aDestinationPath String
     * @throws FileSystemException FileSystemException
     */
    public void validateMove(FileSystem aFileSystem, String aSourcePath, String aDestinationPath) throws FileSystemException;

    /**
     * Validate the input Path for the write to file scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    public void validateFile(FileSystem aFileSystem, String aPath) throws FileSystemException;

    /**
     * Validate the path for following rules: <br>
     * 1. Path not blank <br>
     * 2. Drive must exist <br>
     * 3. Path must exist <br>
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    public void validatePath(FileSystem aFileSystem, String aPath) throws FileSystemException;
}
