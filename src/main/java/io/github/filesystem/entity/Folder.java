package io.github.filesystem.entity;

import io.github.filesystem.enums.NodeType;

/**
 * Entity class for Folder type
 */
public class Folder extends Container {

    public Folder(){
        super();
    }

    public Folder(String aName) {
        super(aName);
    }

    public Folder(String aName, Container aContainer) {
        super(aName, aContainer);
    }

    @Override
    public NodeType getType() {
        return NodeType.FOLDER;
    }
}
