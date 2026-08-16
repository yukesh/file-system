package io.github.filesystem.entity;

import io.github.filesystem.enums.NodeType;

/**
 * Entity class for Zip type
 */
public class Zip extends Container {

    public Zip(){
        super();
    }

    public Zip(String aName) {
        super(aName);
    }

    public Zip(String aName, Container aContainer) {
        super(aName, aContainer);
    }

    @Override
    public NodeType getType() {
        return NodeType.ZIP;
    }

    @Override
    public long getSize(){

        long size = 0;

        for(Node node : getAllNodes()){
            size += node.getSize();
        }

        return size / 2;
    }

}
