package io.github.filesystem.entity;

import io.github.filesystem.helper.FileSystemHelper;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Abstract class for all the container entities (Drive, Folder, Zip).
 */
public abstract class Container extends Node {

    //Map to hold the child containers
    private Map<String, Container> childContainers;
    //Map to hold the child files
    private Map<String, Node> childFiles;

    public Container(){
        super();
        childContainers = new HashMap<>();
        childFiles = new HashMap<>();
    }

    public Container(String aName) {
        super(aName);
        childContainers = new HashMap<>();
        childFiles = new HashMap<>();
    }

    public Container(String aName, Node aParent) {
        super(aName, aParent);
        childContainers = new HashMap<>();
        childFiles = new HashMap<>();
    }

    /**
     * Add child node and set the current instance as parent.
     * @param aNode Node
     */
    public void addChild(Node aNode){
        if(aNode instanceof Container abstractContainer){
            aNode.setParent(this);
            addChildContainer(abstractContainer);
        } else if(aNode instanceof File file){
            aNode.setParent(this);
            addFile(file);
        }
    }

    public Node removeChild(String aName){
        if(childContainers.containsKey(aName)){
            return removeChildContainer(aName);
        }
        return removeFile(aName);
    }

    public void addChildContainer(Container aAbstractContainer){
        aAbstractContainer.setParent(this);
        childContainers.put(aAbstractContainer.getName(), aAbstractContainer);
    }

    public Container removeChildContainer(String aName){
        return childContainers.remove(aName);
    }

    public Container getChildContainer(String aName){
        return childContainers.get(aName);
    }

    public void addFile(Node aNode){
        aNode.setParent(this);
        childFiles.put(aNode.getName(), aNode);
    }

    public Node removeFile(String aName){
        return childFiles.remove(aName);
    }

    @Override
    public long getSize(){

        long size = 0;

        for(Node node : getAllNodes()){
            size += node.getSize();
        }

        return size;
    }

    public Node getChildNode(String aName){
        Node childNode = childContainers.get(aName);
        if(null == childNode){
            childNode = childFiles.get(aName);
        }
        return childNode;
    }

    /**
     * Set to return all the child node names
     * @return Set
     */
    public Set<String> getAllNodeNames(){
        Set<String> nodeSet =
                childContainers.values()
                        .stream()
                        .map(container -> FileSystemHelper.getNodeTypeEmoji(container.getType()) + container.getName())
                        .collect(Collectors.toCollection(TreeSet::new));

        nodeSet.addAll(
                childFiles.values()
                        .stream()
                        .map(node -> FileSystemHelper.getNodeTypeEmoji(node.getType()) + node.getName())
                        .collect(Collectors.toSet()));

        return nodeSet;
    }

    public Set<Node> getAllNodes(){

        Set<Node> nodeSet =
                new HashSet<>(childContainers.values());
        nodeSet.addAll(childFiles.values());

        return nodeSet;
    }

    public Node getFile(String aName){
        return childFiles.get(aName);
    }

}
