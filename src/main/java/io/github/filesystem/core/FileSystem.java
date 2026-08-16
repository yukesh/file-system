package io.github.filesystem.core;

import io.github.filesystem.entity.*;
import io.github.filesystem.enums.NodeType;
import io.github.filesystem.exception.FileSystemException;
import io.github.filesystem.helper.FileSystemHelper;
import io.github.filesystem.validation.FileSystemValidationImpl;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * Core business logic class for the File System Utility
 */
@Slf4j
public class FileSystem implements Operation {

    //Map to hold the Drive
    private Map<String, Drive> driveMap;

    public FileSystem(){
        super();
        driveMap = new HashMap<>();
    }

    public Drive getDrive(String aName){
        return driveMap.get(aName);
    }

    public void addDrive(Drive aDrive){
        driveMap.put(aDrive.getName(), aDrive);
    }

    public Drive removeDrive(String aName){
        return driveMap.remove(aName);
    }

    /**
     * Method to validate and create the requested entity.
     * @param aType NodeType
     * @param aName String
     * @param aPath String
     */
    @Override
    public void create(NodeType aType, String aName, String aPath) {

        try {
            String normalizedPath = FileSystemHelper.normalizeSeparator(aPath);

            //Validation to check for rules. If any rule violated, type of FileSystemException will be thrown.
            FileSystemValidationImpl.getInstance().validateCreate(this, aType, aName, normalizedPath);

            //If the type is Drive, add directly to the file system
            if(NodeType.DRIVE == aType){
                addDrive(new Drive(aName));
                log.info("Drive {} created successfully ", aName);
            } else {
                //Create the non-drive entities (Folder/Zip/File)
                createNonDriveEntity(aType, aName, normalizedPath);
            }

        } catch (FileSystemException fileSystemException) {
            log.error("Error during create entity", fileSystemException);
        }
    }

    /**
     * Method to validate and delete the requested entity.
     * @param aPath String
     */
    @Override
    public void delete(String aPath) {

        try {
            String pathToDelete = FileSystemHelper.normalizeSeparator(aPath);

            FileSystemValidationImpl.getInstance().validateDelete(this, pathToDelete);

            List<String> pathNodeList = FileSystemHelper.getPathNodeList(pathToDelete);
            removeEntity(pathNodeList);
            log.info("Successfully deleted drive {} ", pathToDelete);

        } catch (FileSystemException fileSystemException) {
            log.error("Error during delete entity", fileSystemException);
        }

    }

    /**
     * Move all the files/folder/Zip from source location to target location.
     * @param aSourcePath String
     * @param aDestinationPath String
     */
    @Override
    public void move(String aSourcePath, String aDestinationPath) {
        try {

            FileSystemValidationImpl.getInstance().validateMove(this, aSourcePath, aDestinationPath);

            String sourcePath = FileSystemHelper.normalizeSeparator(aSourcePath);
            List<String> pathNodeList = FileSystemHelper.getPathNodeList(sourcePath);

            /* Remove the node from the source path and get the instance
             * which will be moved to the destination container.*/
            Node sourceNode = removeEntity(pathNodeList);

            String destinationPath = FileSystemHelper.normalizeSeparator(aDestinationPath);
            List<String> destNodeList = FileSystemHelper.getPathNodeList(destinationPath);

            Drive destinationDrive = getDrive(destNodeList.getFirst());
            Container destinationContainer = FileSystemHelper.getLastContainerByPathList(this, destNodeList);

            //Fetch all the child nodes (Container + Files) which should be moved.
            Set<Node> nodeSet = getAllChildNodes(sourceNode);

            nodeSet.forEach(node -> {
                destinationContainer.addChild(node);
                destinationDrive.addCache(node);
            });

            //Reload the cache of the destination drive.
            reloadCache(destinationDrive, destinationContainer);

            //Remove all the entities from the source cache.
            Drive sourceDrive = getDrive(pathNodeList.getFirst());
            if(null != sourceDrive){
                sourceDrive.removeCacheContains(sourcePath);
            }

        } catch (FileSystemException fileSystemException) {
            log.error("Error during move entity", fileSystemException);
        }
    }

    /**
     * Validate and update the content of the Text File
     * @param aPath String
     * @param aContent String
     */
    @Override
    public void writeToFile(String aPath, String aContent) {

        try {
            String normalizedPath = FileSystemHelper.normalizeSeparator(aPath);

            FileSystemValidationImpl.getInstance().validateFile(this, aPath);

            List<String> sourceNodeList = FileSystemHelper.getPathNodeList(normalizedPath);
            String fileName = sourceNodeList.getLast();
            Container container = FileSystemHelper.getContainerFromNodeListAtIndex(this, sourceNodeList, sourceNodeList.size() - 1);
            File file = (File) container.getFile(fileName);
            file.setContent(aContent);

        } catch (FileSystemException fileSystemException) {
            log.error("Error during writing to file ", fileSystemException);
        }

    }

    @Override
    public Container compress(String aPath){

        Zip zip = null;
        try {

            String normalizedPath = FileSystemHelper.normalizeSeparator(aPath);

            FileSystemValidationImpl.getInstance().validatePath(this, normalizedPath);

            List<String> sourceNodeList = FileSystemHelper.getPathNodeList(normalizedPath);
            Container container = FileSystemHelper.getContainerFromNodeListAtIndex(this, sourceNodeList, sourceNodeList.size() - 1);
            String fileName = sourceNodeList.getLast();

            zip = new Zip(fileName + "Zip", container);
            zip.addChild(container.getChildNode(fileName));


        } catch (FileSystemException fileSystemException){
            log.error("Error during compressing ", fileSystemException);
        }

        return zip;
    }

    /**
     * List all the entities under the given path.
     * @param aPath String
     */
    @Override
    public void list(String aPath) {
        try {
            String normalizedPath = FileSystemHelper.normalizeSeparator(aPath);

            FileSystemValidationImpl.getInstance().validatePath(this, normalizedPath);
            List<String> nodeList = FileSystemHelper.getPathNodeList(normalizedPath);
            Container abstractContainer = FileSystemHelper.getLastContainerByPathList(this, nodeList);
            log.info("{} {}", FileSystemHelper.getNodeTypeEmoji(abstractContainer.getType()), abstractContainer.getName());
            abstractContainer.getAllNodeNames().forEach(name -> log.info("   {}", name));
        } catch (FileSystemException fileSystemException){
            log.error("Error while listing child entities ", fileSystemException);
        }
    }

    /**
     * Validate and print the content of Text File.
     * @param aPath String
     */
    @Override
    public void displayFileContent(String aPath){

        try {
            String normalizedPath = FileSystemHelper.normalizeSeparator(aPath);

            FileSystemValidationImpl.getInstance().validateFile(this, aPath);

            List<String> sourceNodeList = FileSystemHelper.getPathNodeList(normalizedPath);
            String fileName = sourceNodeList.getLast();
            Container container = FileSystemHelper.getContainerFromNodeListAtIndex(this, sourceNodeList, sourceNodeList.size() - 1);
            File file = (File) container.getFile(fileName);
            log.info("Content of {} ", normalizedPath);
            log.info(file.getContent());

        } catch (FileSystemException fileSystemException) {
            log.error("Error during writing to file ", fileSystemException);
        }
    }

    /**
     * Update Indices map into the Drive, to update all the nodes,
     * child nodes path string and type.
     * @param aDrive Drive
     * @param aSourceContainer Container
     */
    private void reloadCache(Drive aDrive, Container aSourceContainer){
        Set<Node> nodeSet = aSourceContainer.getAllNodes();
        for(Node node : nodeSet){
            aDrive.addCache(node);
            if(node instanceof Container container){
                reloadCache(aDrive, container);
            }
        }
    }

    /**
     * Return all the child Nodes from the input Drive or Container instance.
     * @param aNode Node
     * @return Set
     */
    private Set<Node> getAllChildNodes(Node aNode){

        Set<Node> nodeSet = new HashSet<>();

        if(aNode instanceof Drive drive){
            nodeSet = drive.getAllNodes();
        } else if(aNode instanceof Container container){
            nodeSet = container.getAllNodes();
        }

        return nodeSet;
    }

    /**
     * Remove the last entity from the input Path Node List.
     * @param aPathNodeList List
     * @return Node
     */
    private Node removeEntity(List<String> aPathNodeList){

        Node node;

        String nodeToRemove = aPathNodeList.getLast();
        log.debug("Entity to move/remove {} ", nodeToRemove);
        //If the entity to delete is a Drive (PathNodeList will contain only 1 element)
        if(aPathNodeList.size() == 1){
            node = removeDrive(nodeToRemove);
        } else {
            //Get the Parent container of the entity to remove
            Container container = FileSystemHelper.getContainerFromNodeListAtIndex(this, aPathNodeList, aPathNodeList.size() - 1);
            node = container.removeChild(nodeToRemove);
            if(null != node) {
                String driveName = aPathNodeList.getFirst();
                String nodePath = node.getPath();
                getDrive(driveName).removeCache(nodePath);
                log.debug("Drive {} cache cleared {} ", driveName, nodePath);
            }
        }

        return node;
    }

    /**
     * Method to validate and create the requested non drive entity.
     * @param aType NodeType
     * @param aName String
     * @param aPath String
     */
    private void createNonDriveEntity(NodeType aType, String aName, String aPath) {

        List<String> nodeList = FileSystemHelper.getPathNodeList(aPath);

        String driveName = nodeList.getFirst();
        Container container = FileSystemHelper.getLastContainerByPathList(this, nodeList);

        Node node = FileSystemHelper.createNode(aType, aName);
        container.addChild(node);
        getDrive(driveName).addCache(node);
        log.info("{} created successfully under {} ", aName, aPath);

    }

    /**
     * TEST ONLY Method to list all the drives and paths.
     */
    public void listIndices(){

        driveMap.forEach((driveName,drive) -> {
            Map<String,NodeType> indexMap  = drive.getNodeTypeCacheMap();
            log.warn("Drive :: {}", driveName);
            indexMap
                    .keySet()
                    .stream()
                    .sorted()
                    .map(name -> FileSystemHelper.getNodeTypeEmoji(indexMap.get(name)) + " " + name)
                    .forEach(path -> log.warn("   {}", path));
        });
    }

    /**
     * TEST ONLY Method to clear all drives.
     */
    public void deleteAll(){
        driveMap.clear();
    }

}
