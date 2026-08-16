package io.github.filesystem.core;

import io.github.filesystem.entity.Container;
import io.github.filesystem.entity.Node;
import io.github.filesystem.enums.NodeType;

public interface Operation {

    /**
     * Method to validate and create the requested entity.
     * @param aType NodeType
     * @param aName String
     * @param aPath String
     */
    public void create(NodeType aType, String aName, String aPath);

    /**
     * Method to validate and delete the requested entity.
     * @param aPath String
     */
    public void delete(String aPath);

    /**
     * Move all the files/folder/Zip from source location to target location.
     * @param aSourcePath String
     * @param aDestinationPath String
     */
    public void move(String aSourcePath, String aDestinationPath);

    /**
     * Validate and update the content of the Text File
     * @param aPath String
     * @param aContent String
     */
    public void writeToFile(String aPath, String aContent);

    /**
     * List all the entities under the given path.
     * @param aPath String
     */
    public void list(String aPath);

    /**
     * Validate and print the content of Text File.
     * @param aPath String
     */
    public void displayFileContent(String aPath);

    /**
     *
     * @param aPath
     * @return
     */
    public Container compress(String aPath);
}
