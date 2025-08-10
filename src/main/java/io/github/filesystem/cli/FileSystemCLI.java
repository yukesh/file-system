package io.github.filesystem.cli;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.entity.Container;
import io.github.filesystem.entity.Drive;
import io.github.filesystem.entity.Node;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.helper.FileSystemConstants;
import io.github.filesystem.helper.FileSystemHelper;

import java.util.Scanner;

/**
 * Command Line Interface for Testing the File System Implementation
 */
public class FileSystemCLI {

    public static void main(String[] aArgs){

        FileSystem fileSystem = new FileSystem();

        Scanner scanner = new Scanner(System.in);

        boolean shouldExit = true;

        System.out.println("*** File System ***");
        System.out.println("*** For Help - h, help, Help");

        while (shouldExit) {
            System.out.print("> ");
            String input = scanner.nextLine();

            String type;
            String name;
            String path;

            switch(input) {

                case "h","help","Help" -> {
                    System.out.println("Available Commands:");
                    System.out.println("  Create        : C / c / create");
                    System.out.println("  Delete        : D / d / delete");
                    System.out.println("  Move          : M / m / move");
                    System.out.println("  Write to File : W / w / write");
                    System.out.println("  List Child    : l / ls / list");
                    System.out.println("  Quit          : Q / q / exit / quit");
                }
                case "c","C","create" -> {
                    System.out.println(
                            "Available Type Options: drive/Drive, folder/Folder, zip/Zip, file/File"
                    );
                    System.out.print("> Type : ");
                    type = scanner.nextLine();
                    System.out.print("> Name : ");
                    name = scanner.nextLine();
                    System.out.print("> Path : ");
                    path = scanner.nextLine();
                    fileSystem.create(FileSystemHelper.getNodeType(type), name, path);
                }
                case "d","D","delete" -> {
                    System.out.print("> Path : ");
                    path = scanner.nextLine();
                    fileSystem.delete(path);
                }
                case "m","M","move" -> {
                    System.out.print("> Source Path : ");
                    String source = scanner.nextLine();
                    System.out.print("> Destination Path : ");
                    String destination = scanner.nextLine();
                    fileSystem.move(source, destination);
                }
                case "w","W","write" -> {
                    System.out.print("> File Path : ");
                    path = scanner.nextLine();
                    System.out.print("> Content : ");
                    String content = scanner.nextLine();
                    fileSystem.writeToFile(path, content);
                }
                case "ls","l","list" -> {
                    System.out.print("> File Path : ");
                    path = scanner.nextLine();
                    fileSystem.list(path);
                }
                case "content" -> {
                    System.out.print("> File Path : ");
                    path = scanner.nextLine();
                    fileSystem.displayFileContent(path);
                }
                //TEST ONLY
                case "ls-all","list-all" -> fileSystem.listIndices();
                //TEST ONLY
                case "mock" -> new MockLoader(fileSystem);
                //TEST ONLY
                case "del-all" -> fileSystem.deleteAll();
                case "q","Q","quit","exit" -> shouldExit = false;
                default -> System.out.print("> For Help - h, help, Help");
            }
        }
        scanner.close();
    }

    /**
     * TEST ONLY Class to load test data for testing.
     */
    private static class MockLoader {

        public MockLoader(FileSystem aFileSystem){

            String path = "C\\Folder1\\Folder2";
            add(aFileSystem, NodeType.FOLDER, path, "Folder3");
            add(aFileSystem, NodeType.FOLDER, path, "NFold4");
            add(aFileSystem, NodeType.ZIP, path, "Zip1");
            add(aFileSystem, NodeType.FILE, path, "File1");
            add(aFileSystem, NodeType.FILE, path, "NewFile10");
            add(aFileSystem, NodeType.FILE, path, "FaFile1");

            path = "C\\Test1";
            add(aFileSystem, NodeType.FOLDER, path, "Fold1");
            add(aFileSystem, NodeType.FILE, path, "File1");

            aFileSystem.addDrive(new Drive("E"));
        }

        public void add(FileSystem aFileSystem, NodeType aType, String aPath, String aName){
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

}
