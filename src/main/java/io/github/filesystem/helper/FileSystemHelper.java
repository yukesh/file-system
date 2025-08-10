package io.github.filesystem.helper;

import io.github.filesystem.core.FileSystem;
import io.github.filesystem.entity.*;
import io.github.filesystem.enums.NodeType;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Helper class for utility methods
 */
public class FileSystemHelper {

    /**
     * Private constructor to ensure the class
     * to have only static methods as this is a helper class.
     */
    private FileSystemHelper(){
        super();
    }

    /**
     * Method to remove the file separator '\' if present at the last index.
     * @param aPath String
     * @return String
     */
    public static String normalizeSeparator(String aPath){

        if(StringUtils.isNotBlank(aPath)){
            int lastIndex = aPath.trim().lastIndexOf(FileSystemConstants.PATH_SEPARATOR);
            if(lastIndex == (aPath.length() - 1)){
                aPath = aPath.substring(0,lastIndex);
            }
        }
        return aPath;
    }

    /**
     * Split the input path by '\' delimiter and return as list of nodes.
     * @param aPath String
     * @return List
     */
    public static List<String> getPathNodeList(String aPath){
        return new ArrayList<>(Arrays.asList(aPath.split(FileSystemConstants.PATTERN_PATH_SEPARATOR)));
    }

    /**
     * Method to traverse the list of node names and get the last container.
     * @param aFileSystem FileSystem
     * @param aPath List
     * @return Container
     */
    public static Container getLastContainerByPath(FileSystem aFileSystem, String aPath){
        return getContainerFromNodeListAtIndex(aFileSystem, getPathNodeList(aPath), null);
    }

    /**
     * Method to traverse the list of node names and get the last container.
     * @param aFileSystem FileSystem
     * @param aNodeList List
     * @return Container
     */
    public static Container getLastContainerByPathList(FileSystem aFileSystem, List<String> aNodeList){
        return getContainerFromNodeListAtIndex(aFileSystem, aNodeList, null);
    }

    /**
     * Method to traverse the list of node names (split from the path by file separator '\' as delimiter)
     * and get the container at the requested index. <br>
     * If the index is 0, then return the Drive instance. <br>
     * If index is not provided, then the last element is returned. <br>
     *
     * @param aNodeList List
     * @param aNodeIndex int
     * @return Container
     */
    public static Container getContainerFromNodeListAtIndex(FileSystem aFileSystem, List<String> aNodeList, Integer aNodeIndex) {

        Container container = null;
        if(null != aNodeIndex &&  aNodeIndex == 0){
            container = aFileSystem.getDrive(aNodeList.getFirst());

        } else {
            for (int index = 0; index < aNodeList.size(); index++) {

                if (null != aNodeIndex && index == aNodeIndex) {
                    break;
                }

                String nodeName = aNodeList.get(index);
                //First index always the Drive.
                if (index == 0) {
                    container = aFileSystem.getDrive(nodeName);
                } else if (null != container) {
                    container = container.getChildContainer(nodeName);
                }
            }
        }

        return container;
    }

    /**
     * Create Node instance based on the input type.
     * @param aType NodeType
     * @param aName String
     * @return Node
     */
    public static Node createNode(NodeType aType, String aName){

        return switch (aType) {
            case NodeType.FOLDER -> new Folder(aName);
            case NodeType.ZIP -> new Zip(aName);
            case NodeType.FILE -> new File(aName);
            default -> null;
        };
    }

    /**
     * Return an emoji for the input NodeType.
     * @param aType NodeType
     * @return String
     */
    public static String getNodeTypeEmoji(NodeType aType){
        return switch (aType) {
            case NodeType.FOLDER -> "\uD83D\uDCC1 ";
            case NodeType.ZIP -> "\uD83D\uDCE6 ";
            case NodeType.DRIVE -> "\uD83D\uDCBD ";
            case NodeType.FILE ->  "\uD83D\uDCC4 ";
            default -> "";
        };
    }

    /**
     * Return the NodeType based on the input string
     * @param aType String
     * @return NodeType
     */
    public static NodeType getNodeType(String aType){

        return switch(aType) {
            case "drive", "Drive" -> NodeType.DRIVE;
            case "folder", "Folder" -> NodeType.FOLDER;
            case "zip", "Zip" -> NodeType.ZIP;
            case "file", "File" -> NodeType.FILE;
            default -> null;
        };
    }
}
