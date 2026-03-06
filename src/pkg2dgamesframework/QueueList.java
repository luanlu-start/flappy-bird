package pkg2dgamesframework;

import java.util.LinkedList;

/**
 * A specialized queue implementation that extends LinkedList.
 * This class provides a simplified queue interface with push and pop operations,
 * while inheriting all the functionality of LinkedList.
 * 
 * @param <T> The type of elements stored in this queue
 * @author Group 6 - SE1907
 */
public class QueueList<T> extends LinkedList<T> {
    
    /**
     * Adds an item to the end of the queue.
     * This is equivalent to the addLast method in LinkedList.
     * 
     * @param item The element to add to the queue
     */
    public void push(T item) {
        addLast(item);
    }
    
    /**
     * Retrieves and removes the head of the queue.
     * This is equivalent to the removeFirst method in LinkedList.
     * 
     * @return The head element that was removed from the queue
     * @throws java.util.NoSuchElementException if the queue is empty
     */
    public T pop() {
        return removeFirst();
    }
}