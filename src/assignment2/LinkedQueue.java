//Name: Abeer Abu Shiekah
//ID: 1097512

package assignment2;
import java.util.NoSuchElementException;
public class LinkedQueue<T> {
    //Private class for a special node for linkedQueue
    private static class QNode<T> {
        private T data;
        private QNode<T> next;
 
        QNode(T data) { 
            this.data = data; 
        }
    }
    
    private QNode<T> front;
    private QNode<T> rear;
    private int size;
 
    public LinkedQueue() {
        front = null;
        rear = null;
        size = 0;
    }
    
    public void enqueue(T data) {
        QNode<T> newNode = new QNode<>(data);
        if(rear == null) {
            front = newNode;
        }
        else {
           rear.next = newNode;
        }
        rear = newNode;
        size++;
    }
    
    public T dequeue() {
        if(isEmpty())
            throw new NoSuchElementException("Queue is empty");
        QNode<T> newFront = front.next;
        QNode<T> oldFront = front;
        
        front = newFront;
        
        if(front == null) {
            rear = null;
        }
        size--;
        return oldFront.data;
    }
    
    public T peek() {
        if(isEmpty()) 
             throw new NoSuchElementException("Queue is empty");
        return front.data;
    }
    
    public boolean isEmpty() {
        return front == null && rear == null;
    }
    
    public int size() {
        return size;
    }   
}
