package io.github.filesystem.entity;

import io.github.filesystem.enums.NodeType;
import lombok.Getter;
import lombok.Setter;

/**
 * Base Abstract Entity which will be extended by
 * 1. File
 * 2. Containers (Drive, Folder, Zip)
 */
@Setter
@Getter
public abstract class Node {

    private String name;
    private Node parent;
    public abstract NodeType getType();

    public Node(){
        super();
    }

    public Node(String aName){
        setName(aName);
    }

    public Node(String aName, Node aParent){
        setName(aName);
        setParent(aParent);
    }

    public long getSize(){
        return 0;
    }

    /**
     * Return full absolute path of the node.
     * @return String
     */
    public String getPath(){
        StringBuilder pathBuilder = new StringBuilder();
        if(null != parent){
            pathBuilder.append(parent.getPath()).append("\\");
        }
        return pathBuilder.append(getName()).toString();
    }

}
