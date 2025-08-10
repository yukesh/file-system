package io.github.filesystem.entity;

import io.github.filesystem.enums.NodeType;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * Entity class for Drive type
 */
public class Drive extends Container {

    /* Map to act as index cache to hold the entity path and type,
     * for faster accessing.*/
    @Getter
    private Map<String,NodeType> nodeTypeCacheMap;

    public Drive(){
        super();
        nodeTypeCacheMap = new HashMap<>();
    }

    public Drive(String aName) {
        super(aName);
        nodeTypeCacheMap = new HashMap<>();
    }

    public Drive(String aName, Container aContainer) {
        super(aName, aContainer);
        nodeTypeCacheMap = new HashMap<>();
    }

    @Override
    public void setParent(Node aNode){
        super.setParent(null);
    }

    @Override
    public NodeType getType() {
        return NodeType.DRIVE;
    }

    public void addCache(Node aNode){
        if(null != aNode) {
            nodeTypeCacheMap.put(aNode.getPath(), aNode.getType());
        }
    }

    public void removeCache(String aPath){
        nodeTypeCacheMap.remove(aPath);
    }

    /**
     * Remove the index map if the input keyword is present in the KeySet.
     * @param aPath String
     */
    public void removeCacheContains(String aPath){
        nodeTypeCacheMap
                .entrySet()
                .removeIf(entry -> entry.getKey().contains(aPath));
    }

    public boolean isPresent(String aPath){
        return nodeTypeCacheMap.containsKey(aPath);
    }

    public NodeType getTypeFromCache(String aPath){
        return nodeTypeCacheMap.get(aPath);
    }

}
