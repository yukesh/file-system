package io.github.filesystem.entity;

import io.github.filesystem.enums.NodeType;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity class for File type
 */
@Setter
@Getter
public class File extends Node {

    String content;

    public File(){
        super();
    }

    public File(String aName){
        setName(aName);
    }

    public File(String aName, Node aParent){
        setName(aName);
        setParent(aParent);
    }

    @Override
    public NodeType getType() {
        return NodeType.FILE;
    }

    @Override
    public long getSize(){
        return null != content ? content.length() : 0;
    }

}
