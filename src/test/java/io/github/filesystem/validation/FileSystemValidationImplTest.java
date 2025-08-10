package io.github.filesystem.validation;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.exception.*;
import io.github.filesystem.mock.FileSystemMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test Class to validate the File System Rules
 */
public class FileSystemValidationImplTest {

    private FileSystemValidationImpl validationImpl;
    private FileSystem fileSystem;

    @BeforeEach
    public void setUp() {
        validationImpl =  FileSystemValidationImpl.getInstance();
        fileSystem = FileSystemMock.getInstance();
    }

    @AfterEach
    public void tearDown() {
        validationImpl = null;
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Type is missing then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreateTypeRequired() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem,null, "NA", "NA")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_TYPE));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Name is missing then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreateNameRequired() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem,NodeType.DRIVE, null, "NA")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_NAME));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Name contains special character then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreateNameSpecialCharacter() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.DRIVE, "A&", "NA")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_INVALID_NAME));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Name contains alphanumeric then no exception should be thrown. <br>
     * Expected Output: No Exception.
     */
    @Test
    public void validateCreateName() {

        assertDoesNotThrow(() -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "1Folder60", "D"));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Drive already exists, then PathExistException should be thrown. <br>
     * Expected Output: PathExistException.
     */
    @Test
    public void validateCreateExistingDrive() {

        PathExistException exception = assertThrows(
                PathExistException.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.DRIVE, "D", null)
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_DRIVE_EXISTS));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Drive tried to create and does not exist, then No exception should be thrown. <br>
     * Expected Output: No Exception.
     */
    @Test
    public void validateCreateDrive() {
        assertDoesNotThrow(() -> validationImpl.validateCreate(fileSystem, NodeType.DRIVE, "F", null));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Drive tried to create inside an entity, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreateDriveUnderEntity() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.DRIVE, "F", "D")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_INVALID_PATH_DRIVE));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create and path is not provided, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreateEntityWithNoPath() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder1", null)
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_PATH));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create and the drive from path is invalid, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateCreateEntityWithInvalidDriveInPath() {

        //The Drive G is not available in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder1", "G\\Folder")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create and the path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateCreateEntityNonExistencePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder1", "C\\Folder1\\Folder2\\Folder99")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create is already exist, then PathExistException should be thrown. <br>
     * Expected Output: PathExistException.
     */
    @Test
    public void validateCreateEntityAlreadyExist() {

        //The Folder3 already exists under Folder2 in the FileSystem.
        PathExistException exception = assertThrows(
                PathExistException.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder3", "C\\Folder1\\Folder2")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_EXISTS));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create is already exist under drive, then PathExistException should be thrown. <br>
     * Expected Output: PathExistException.
     */
    @Test
    public void validateCreateEntityAlreadyExistUnderDrive() {

        //The Folder3 already exists under Folder2 in the FileSystem.
        PathExistException exception = assertThrows(
                PathExistException.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder1", "C")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_EXISTS));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create does not exist and the path is valid, then no exception should be thrown. <br>
     * Expected Output: No Exception.
     */
    @Test
    public void validateCreateEntity() {

        assertDoesNotThrow(
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "TestFolder88", "C\\Folder1\\Folder2"));

    }

    /**
     * Function: Create Entity <br>
     * Scenario: If an entity is created under a file, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateCreatePathIsFile() {

        //The Folder3 already exists under Folder2 in the FileSystem.
        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "FolderXx", "C\\Folder1\\Folder2\\File1")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_INVALID_PATH_TYPE));
    }

    /**
     * Function: Create Entity <br>
     * Scenario: If the Folder tried to create does not exist and the path is valid Zip, then no exception should be thrown. <br>
     * Expected Output: No Exception.
     */
    @Test
    public void validateCreateEntityInsideZip() {

        assertDoesNotThrow(
                () -> validationImpl.validateCreate(fileSystem, NodeType.FOLDER, "Folder5", "C\\Folder1\\Folder2\\Zip1"));
    }

    /**
     * Function: Delete Entity <br>
     * Scenario: If the path is not provided, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateDeleteEntityWithNoPath() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateDelete(fileSystem, null)
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_PATH));
    }

    /**
     * Function: Delete Entity <br>
     * Scenario: If the Folder tried to delete and the drive from path is invalid, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateDeleteEntityWithInvalidDriveInPath() {

        //The Drive G is not available in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateDelete(fileSystem, "G\\Folder")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Delete Entity <br>
     * Scenario: If the Folder tried to delete and the path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateDeleteEntityNonExistencePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateDelete(fileSystem,  "C\\Folder1\\Folder2\\Folder99")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the source path is not provided, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateMoveEntityWithSourceNoPath() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateMove(fileSystem, null, "E")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_PATH));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the source path has invalid drive, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateMoveEntityWithInvalidDriveInSourcePath() {

        //The Drive G is not available in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateMove(fileSystem, "G\\Folder", "E")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the source path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateMoveEntityNonExistenceSourcePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateMove(fileSystem,  "C\\Folder1\\Folder2\\Folder99", "E")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the destination path is not provided, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateMoveEntityWithDestinationNoPath() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateMove(fileSystem, "C\\Folder1", null)
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_PATH));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the destination path has invalid drive, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateMoveEntityWithInvalidDriveInDestinationPath() {

        //The Drive G is not available in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateMove(fileSystem, "C\\Folder1", "X")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the destination path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateMoveEntityNonExistenceDestinationPath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateMove(fileSystem,  "C\\Folder1", "D\\TEST")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Move Entity <br>
     * Scenario: If the destination path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateMoveEntityDestinationFilePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateMove(fileSystem,  "C\\Folder1", "C\\Folder1\\Folder2\\File1")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_INVALID_TARGET_PATH));
    }

    /**
     * Function: Write To File Entity <br>
     * Scenario: If the path is not provided, then IllegalFileSystemOperation should be thrown. <br>
     * Expected Output: IllegalFileSystemOperation.
     */
    @Test
    public void validateFileEntityWithNoPath() {

        IllegalFileSystemOperation exception = assertThrows(
                IllegalFileSystemOperation.class,
                () -> validationImpl.validateFile(fileSystem, null)
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_BLANK_PATH));
    }

    /**
     * Function: Write To File Entity <br>
     * Scenario: If the path has invalid drive, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateFileEntityWithInvalidDriveInPath() {

        //The Drive G is not available in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateFile(fileSystem, "X\\Folder1")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Write To File Entity <br>
     * Scenario: If the path is not found, then PathNotFoundException should be thrown. <br>
     * Expected Output: PathNotFoundException.
     */
    @Test
    public void validateFileEntityNonExistencePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        PathNotFoundException exception = assertThrows(
                PathNotFoundException.class,
                () -> validationImpl.validateFile(fileSystem,  "C\\Folder1\\File")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_PATH_NOT_FOUND));
    }

    /**
     * Function: Write To File Entity <br>
     * Scenario: If the path is not found, then NotTextFileException should be thrown. <br>
     * Expected Output: NotTextFileException.
     */
    @Test
    public void validateFileEntityNonFilePath() {

        //The Folder99 is not available under Folder2 in the FileSystem.
        NotTextFileException exception = assertThrows(
                NotTextFileException.class,
                () -> validationImpl.validateFile(fileSystem,  "C\\Folder1\\Folder2")
        );

        assertTrue(exception.getMessage().contains(FileSystemErrorConstants.MSG_NOT_TEXT_FILE));
    }


}
