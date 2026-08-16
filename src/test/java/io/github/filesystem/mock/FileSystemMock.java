package io.github.filesystem.mock;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.entity.*;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.helper.FileSystemConstants;
import io.github.filesystem.helper.FileSystemHelper;

public class FileSystemMock {

    public static FileSystem getInstance() {
        FileSystem fileSystem = new FileSystem();
        addDrivesAndFolders(fileSystem);
        return fileSystem;
    }

    /**
     *
     * @param aFileSystem FileSystem
     */
    public static void addDrivesAndFolders(FileSystem aFileSystem){

        aFileSystem.addDrive(new Drive("D"));

        String path = "C\\Folder1\\Folder2";
        add(aFileSystem, NodeType.FOLDER, path, "Folder3");
        add(aFileSystem, NodeType.FOLDER, path, "NFold4");
        add(aFileSystem, NodeType.ZIP, path, "Zip1");
        add(aFileSystem, NodeType.FILE, path, "File1");
        add(aFileSystem, NodeType.FILE, path, "NewFile10");
        add(aFileSystem, NodeType.FILE, path, "FaFile1");

        path = "C\\Folder1";
        add(aFileSystem, NodeType.ZIP, path, "FZip1");

        add(aFileSystem, NodeType.FILE, "C\\Folder1\\Folder2\\Zip1", "TestFile1");
    }

    public static void add(FileSystem aFileSystem, NodeType aType, String aPath, String aName){
        Drive drive = null;
        Container abstractContainer = null;
        String[] pathArr = aPath.split(FileSystemConstants.PATTERN_PATH_SEPARATOR);
        for(int index = 0; index < pathArr.length; index++){
            String name = pathArr[index];
            if(index == 0){
                drive = aFileSystem.getDrive(name);
                if(null == drive){
                    aFileSystem.addDrive(new Drive(name));
                    drive = aFileSystem.getDrive(name);
                }
                abstractContainer = aFileSystem.getDrive(name);
            } else {
                if(null != abstractContainer) {
                    Node tempContainer = abstractContainer.getChildContainer(name);
                    if (tempContainer == null) {
                        tempContainer = FileSystemHelper.createNode(NodeType.FOLDER, name);
                        if (null != tempContainer) {
                            abstractContainer.addChild(tempContainer);
                            drive.addCache(tempContainer);
                        }
                    }
                    if(tempContainer instanceof  Container container){
                        abstractContainer = container;
                    }
                }
            }
        }

        if(null != abstractContainer && null != drive && pathArr.length > 1){
            Node node = FileSystemHelper.createNode(aType,aName);
            abstractContainer.addChild(node);
            drive.addCache(node);
        }
    }

}
