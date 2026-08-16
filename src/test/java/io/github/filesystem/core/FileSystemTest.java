package io.github.filesystem.core;

import io.github.filesystem.entity.Container;
import io.github.filesystem.entity.File;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.helper.FileSystemHelper;
import io.github.filesystem.mock.FileSystemMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test Class to validate the File System operations.
 */
public class FileSystemTest {

    private FileSystem fileSystem;

    @BeforeEach
    public void setUp() {
        fileSystem = FileSystemMock.getInstance();
    }

    @AfterEach
    public void tearDown() {
        fileSystem = null;
    }

    /**
     * Validate the Create Entity operation
     */
    @Test
    public void create() {

        //Throw exception as name is missing
        fileSystem.create(NodeType.DRIVE, null, null);

        //Create a Drive
        fileSystem.create(NodeType.DRIVE, "I", null);
        assertNotNull(fileSystem.getDrive("I"));

        //Create a Folder under the drive
        fileSystem.create(NodeType.FOLDER, "TestFolder", "I");
        assertNotNull(FileSystemHelper.getLastContainerByPath(fileSystem, "I\\TestFolder"));

    }

    /**
     * Validate the Delete Entity operation
     */
    @Test
    public void delete() {

        //Throw exception as the path is not present.
        fileSystem.delete("C\\Folder1\\Folder2\\NoTestFile");

        //Delete the path
        fileSystem.delete("C\\Folder1\\Folder2");
        assertNull(FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2"));

    }

    /**
     * Validate the Move Entity operation
     */
    @Test
    public void move() {

        fileSystem.create(NodeType.ZIP, "FZip1", "C\\Folder1");
        fileSystem.create(NodeType.ZIP, "FZipCp1", "C\\Folder1\\FZip1");

        //Throw exception as source drive invalid
        fileSystem.move("H","D");

        //Move Zip
        fileSystem.move("C\\Folder1\\FZip1","D");
        assertTrue(fileSystem.getDrive("D").isPresent("D\\FZipCp1"));

        //Move the entire drive
        fileSystem.move("C","D");

        fileSystem.list("D\\Folder1\\Folder2");

        assertTrue(fileSystem.getDrive("D").isPresent("D\\Folder1\\Folder2\\Zip1"));
    }

    /**
     * Validate the Write To File operation
     */
    @Test
    public void writeToFile() {

        //Throw exception as the path is not present.
        fileSystem.writeToFile("C\\Folder1\\Folder2\\InvalidFile", "New Content");

        //Update the Content of a File
        fileSystem.writeToFile("C\\Folder1\\Folder2\\Zip1\\TestFile1", "Unit Testing Content");

        fileSystem.displayFileContent("C\\Folder1\\Folder2\\Zip1\\TestFile1");

        Container container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2\\Zip1");
        File file = (File) container.getFile("TestFile1");
        assertNotNull(file);
        assertEquals("Unit Testing Content", file.getContent());


        assertEquals(20, file.getSize());


        container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2\\Zip1");
        assertEquals(10, container.getSize());
    }

    @Test
    public void compress(){

        String path = "C\\Folder1\\Folder2\\File1";

        //Update the Content of a File
        fileSystem.writeToFile("C\\Folder1\\Folder2\\File1", "Unit Testing Content");

        fileSystem.displayFileContent("C\\Folder1\\Folder2\\File1");

        Container container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2");
        File file = (File) container.getFile("File1");
        assertNotNull(file);
        assertEquals("Unit Testing Content", file.getContent());


        assertEquals(20, file.getSize());


        container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2");
        assertEquals(20, container.getSize());


        Container zip = fileSystem.compress(path);
        assertEquals(10, zip.getSize());


    }

    @Test
    public void compress01(){

        String path = "C\\Folder1\\Folder2";

        //Update the Content of a File
        fileSystem.writeToFile("C\\Folder1\\Folder2\\File1", "Unit Testing Content");

        fileSystem.writeToFile("C\\Folder1\\Folder2\\NewFile10", "Unit Testing Content 100");

        fileSystem.displayFileContent("C\\Folder1\\Folder2\\File1");

        Container container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2");
        File file = (File) container.getFile("File1");
        assertNotNull(file);
        assertEquals("Unit Testing Content", file.getContent());


        assertEquals(20, file.getSize());


        container = FileSystemHelper.getLastContainerByPath(fileSystem, "C\\Folder1\\Folder2");
        assertEquals(44, container.getSize());


        Container zip = fileSystem.compress(path);
        assertEquals(22, zip.getSize());


    }

}
