//Name: Abeer Abu Shiekah
//ID: 1097512

package assignment2;
public class CircularDoublyLinkedList<T>{
    private Node<T> head;
    private int size;
    
    CircularDoublyLinkedList() {
        head = null;
        size = 0;
    }
    
    public void addLast(T data) {
        Node<T> newNode = new Node<>(data);
        if(head==null) {
            head= newNode;
            head.next = newNode;
            head.prev = newNode;
        }
        else {
            Node<T> last = head.prev;
            last.next = newNode;
            newNode.prev = last;
            newNode.next = head;
            head.prev = newNode;
        }
        size++;
    }
    
    public void insertAfter(Node <T> node, T data) {
        Node<T> newNode = new Node<>(data);
        Node<T> originalNext = node.next;
        newNode.next = originalNext;
        originalNext.prev = newNode;
        newNode.prev = node;
        node.next = newNode; 
        size++;
    }
    
    public void remove(Node<T> node) {
        if (node == null || head == null || size == 0) {
            return;
        }
        else if(size==1) {
            head = null;
        }
        else {
            Node<T> nodePrevious = node.prev;
            Node<T> nodeNext = node.next;
            nodePrevious.next = nodeNext;
            nodeNext.prev = nodePrevious;
            if(node == head) {
                head=node.next;
            }
        }
        node.prev = null;
        node.next = null;
        size--;
    }
    
    public Node<T> getHead() {
        return head;
    }
    
    public int size() {
        return size;
    }
}
