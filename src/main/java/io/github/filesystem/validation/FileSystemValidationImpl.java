package io.github.filesystem.validation;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.entity.Drive;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.exception.*;
import io.github.filesystem.helper.FileSystemConstants;
import io.github.filesystem.helper.FileSystemHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * Validation class to verify the input parameters
 * and throw type of FileSystemException
 */
@Slf4j
public class FileSystemValidationImpl extends AbstractValidationImpl {

    private FileSystemValidationImpl(){
        super();
    }

    private static class Singleton {
        private static final FileSystemValidationImpl INSTANCE = new FileSystemValidationImpl();
    }

    /**
     * Singleton instance
     * @return FileSystemValidationImpl
     */
    public static FileSystemValidationImpl getInstance() {
        return Singleton.INSTANCE;
    }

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
    @Override
    public void validateCreate(FileSystem aFileSystem, NodeType aType, String aName, String aPath) throws FileSystemException {

        //If the type is null, then throw IllegalFileSystemOperation
        validateIllegalOperationValidation(Objects::isNull, aType, FileSystemErrorConstants.MSG_BLANK_TYPE);

        validateName(aFileSystem, aType, aName);

        /* 1. A drive cannot be created in another entity (Drive/Folder/Zip), hence the input path should be blank
         * 2. For all other entity creation, the path is mandatory. */
        if(NodeType.DRIVE == aType){
            validateIllegalOperationValidation(StringUtils::isNotBlank, aPath, FileSystemErrorConstants.MSG_INVALID_PATH_DRIVE + aPath);

        } else {
            validateIllegalOperationValidation(StringUtils::isBlank, aPath, FileSystemErrorConstants.MSG_BLANK_PATH);

            //The First index of the array is considered as Drive
            List<String> pathNodeList = FileSystemHelper.getPathNodeList(aPath);
            Drive drive = aFileSystem.getDrive(pathNodeList.getFirst());

            //Validate the drive or the path existence.
            validatePath(aFileSystem, aPath, pathNodeList);

            //Validate if the path is a File.
            NodeType pathType = drive.getTypeFromCache(aPath);
            validateIllegalOperationValidation(IS_FILE, pathType, FileSystemErrorConstants.MSG_INVALID_PATH_TYPE);

            //If the entity is already present, then throw PathExistException
            String entityAbsPath = aPath + FileSystemConstants.PATH_SEPARATOR + aName;
            validatePathExistsException(drive::isPresent, entityAbsPath, FileSystemErrorConstants.MSG_PATH_EXISTS + entityAbsPath);
        }


    }

    /**
     * Validate the input Path for the delete entity scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    @Override
    public void validateDelete(FileSystem aFileSystem, String aPath) throws FileSystemException {
        validatePath(aFileSystem, aPath);
    }

    /**
     * Validate the input SourcePath & DestinationPath for the move scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aSourcePath String
     * @param aDestinationPath String
     * @throws FileSystemException FileSystemException
     */
    @Override
    public void validateMove(FileSystem aFileSystem, String aSourcePath, String aDestinationPath) throws FileSystemException {
        validatePath(aFileSystem, aSourcePath);
        validateDestinationPath(aFileSystem, aDestinationPath);
    }

    /**
     * Validate the input Path for the write to file scenario.
     * If the rules are violated, the type of FileSystemException will be thrown.
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    @Override
    public void validateFile(FileSystem aFileSystem, String aPath) throws FileSystemException {

        validateIllegalOperationValidation(StringUtils::isBlank, aPath, FileSystemErrorConstants.MSG_BLANK_PATH);

        List<String> pathNodeList = FileSystemHelper.getPathNodeList(aPath);

        //Validate the drive or the path existence.
        validatePath(aFileSystem, aPath, pathNodeList);

        //The First index of the array is considered as Drive
        Drive drive = aFileSystem.getDrive(pathNodeList.getFirst());
        NodeType pathType = drive.getTypeFromCache(aPath);
        validateNotTextFileException(IS_NOT_FILE, pathType, FileSystemErrorConstants.MSG_NOT_TEXT_FILE + aPath);
    }

    /**
     * Validate the path for following rules: <br>
     * 1. Path not blank <br>
     * 2. Drive must exist <br>
     * 3. Path must exist <br>
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    @Override
    public void validatePath(FileSystem aFileSystem, String aPath) throws FileSystemException {

        validateIllegalOperationValidation(StringUtils::isBlank, aPath, FileSystemErrorConstants.MSG_BLANK_PATH);
        //Validate the drive or the path existence.
        validatePath(aFileSystem, aPath, FileSystemHelper.getPathNodeList(aPath));

    }

    /**
     * Validate the path for following rules: <br>
     * 1. Drive must exist <br>
     * 2. Path must exist within the Drive <br>
     * @param aFileSystem FileSystem
     * @param aPath String
     * @param aPathNodeList List
     * @throws FileSystemException FileSystemException
     */
    protected void validatePath(FileSystem aFileSystem, String aPath, List<String> aPathNodeList) throws FileSystemException {

        Drive drive = aFileSystem.getDrive(aPathNodeList.getFirst());

        //When the drive or the path is not found, then throw PathNotFoundException
        if(null == drive || (aPathNodeList.size() > 1 && !drive.isPresent(aPath))){
            throw new PathNotFoundException(FileSystemErrorConstants.MSG_PATH_NOT_FOUND + aPath);
        }
    }

    /**
     * Validate the destination path for following rules: <br>
     * 1. Path must exist <br>
     * 2. Drive must exist <br>
     * 3. Path must exist within the Drive <br>
     * 4. Path is not a file <br>
     * @param aFileSystem FileSystem
     * @param aPath String
     * @throws FileSystemException FileSystemException
     */
    protected void validateDestinationPath(FileSystem aFileSystem, String aPath) throws FileSystemException {

        validateIllegalOperationValidation(StringUtils::isBlank, aPath, FileSystemErrorConstants.MSG_BLANK_PATH);
        List<String> pathNodeList = FileSystemHelper.getPathNodeList(aPath);

        validatePath(aFileSystem, aPath, pathNodeList);

        //Validate if the path is a File.
        Drive drive = aFileSystem.getDrive(pathNodeList.getFirst());
        NodeType pathType = drive.getTypeFromCache(aPath);
        validateIllegalOperationValidation(IS_FILE, pathType, FileSystemErrorConstants.MSG_INVALID_TARGET_PATH);

    }

    /**
     * Validate the name for following rules: <br>
     * 1. Primitive Validation <br>
     * 2. Drive already exists <br>
     * @param aFileSystem FileSystem
     * @param aType NodeType
     * @param aName String
     * @throws FileSystemException FileSystemException
     */
    protected void validateName(FileSystem aFileSystem, NodeType aType, String aName) throws FileSystemException {

        validateName(aName);

        //When a drive is being created and the same already exists, the PathExistException should be thrown.
        if(NodeType.DRIVE == aType && null != aFileSystem.getDrive(aName)){
            throw new PathExistException(FileSystemErrorConstants.MSG_DRIVE_EXISTS + aName);
        }
    }

    /**
     * Validate the name for following rules: <br>
     * 1. Must not be null or empty, otherwise throw IllegalFileSystemOperation <br>
     * 2. Must be AlphaNumeric, otherwise throw IllegalFileSystemOperation <br>
     * @param aName String
     * @throws FileSystemException FileSystemException
     */
    protected void validateName(String aName) throws FileSystemException {

        validateIllegalOperationValidation(StringUtils::isBlank, aName, FileSystemErrorConstants.MSG_BLANK_NAME);
        validateIllegalOperationValidation(PREDICATE_ALPHA_NUM, aName, FileSystemErrorConstants.MSG_INVALID_NAME + aName);
    }

}
