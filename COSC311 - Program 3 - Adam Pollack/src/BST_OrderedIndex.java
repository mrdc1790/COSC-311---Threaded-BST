import java.util.Locale;

public class BST_OrderedIndex {
    private int numElems;
    private BST_IndexRecord head, tail, rover;

    //sets up the LinkedList with a front and back
    public BST_OrderedIndex(){
        head = null;
        tail = null;
        rover = null;
        numElems = 0;
    }

    //used by the Node to get the front value
    public BST_IndexRecord getRover(){
        return rover;
    }

    //used to determine whether the LinkedList is empty
    public boolean isEmpty(){
        return (numElems == 0);
    }

    //used to add the record in their respective placement
    public void addRecord(BST_IndexRecord record) {
        if (this.isEmpty()) {
            head = record;
            tail = record;
            rover = record;
        } else {
            BST_IndexRecord currentRecord = rover;
            boolean recordToAdd = false;
            while (!recordToAdd) {
                if (currentRecord.compareTo(record) < 0) {
                    if (currentRecord.isRightAThread()) {
                        if (currentRecord.isTheTail()) {
                            tail = record;
                            currentRecord.setRightChild(record);
                            record.setRightChildAsThread(currentRecord.getRightChild());
                            record.setLeftChildAsThread(currentRecord);
                            recordToAdd = true;
                        } else {
                            record.setRightChildAsThread(currentRecord.getRightChild());
                            currentRecord.setRightChild(record);
                            record.setLeftChildAsThread(currentRecord);
                            recordToAdd = true;

                        }
                    } else {
                        currentRecord = currentRecord.getRightChild();
                    }
                } else {
                    if (currentRecord.isLeftAThread()) {
                        if (currentRecord.isTheHead()) {
                            head = record;
                            currentRecord.setLeftChild(record);
                            record.setLeftChildAsThread(record);
                            record.setRightChildAsThread(currentRecord);
                            recordToAdd = true;
                        } else {
                            record.setLeftChildAsThread(currentRecord.getLeftChild());
                            currentRecord.setLeftChild(record);
                            record.setRightChildAsThread(currentRecord);
                            recordToAdd = true;
                        }
                    } else {
                        currentRecord = currentRecord.getLeftChild();
                    }
                }
            }
        }
        numElems++;
    }

    public void deleteRecord_CaseA(String key) {
        BST_IndexRecord node = find(key);
        if (node != null && node.hasNoChildren()) {
            deleteRecord(key, node.getWhere());
        }
    }

    public void deleteRecord_CaseB(String key) {
        BST_IndexRecord node = find(key);
        if (node != null && !node.hasNoChildren() && !node.hasTwoChildren()) {
            deleteRecord(key, node.getWhere());
        }
    }

    public void deleteRecord(String key) {
        BST_IndexRecord node = find(key);
        if (node != null) {
            deleteRecord(key, node.getWhere());
        }
    }

    // Several database rows can have the same first or last name.
    public void deleteRecord(String key, int where) {
        String normalized = key.toLowerCase(Locale.ROOT);
        BST_IndexRecord parent = null;
        BST_IndexRecord node = rover;
        while (node != null) {
            int comparison = normalized.compareTo(node.getKey());
            if (comparison == 0 && where == node.getWhere()) {
                remove(node, parent);
                return;
            }
            parent = node;
            node = childInDirection(node, comparison);
        }
    }

    private void remove(BST_IndexRecord node, BST_IndexRecord parent) {
        if (node.hasTwoChildren()) {
            // The rightmost entry of the left subtree has at most one child.
            BST_IndexRecord predecessorParent = node;
            BST_IndexRecord predecessor = node.getLeftChild();
            while (predecessor.hasRightChild()) {
                predecessorParent = predecessor;
                predecessor = predecessor.getRightChild();
            }
            node.copyEntryFrom(predecessor);
            node = predecessor;
            parent = predecessorParent;
        }

        BST_IndexRecord before = previous(node);
        BST_IndexRecord after = next(node);
        BST_IndexRecord replacement = node.hasLeftChild() ? node.getLeftChild()
                : node.hasRightChild() ? node.getRightChild() : null;

        if (parent == null) {
            rover = replacement;
        } else if (parent.hasLeftChild() && parent.getLeftChild() == node) {
            if (replacement != null) {
                parent.setLeftChild(replacement);
            } else {
                parent.setLeftChildAsThread(before == node ? parent : before);
            }
        } else if (replacement != null) {
            parent.setRightChild(replacement);
        } else {
            parent.setRightChildAsThread(after == node ? parent : after);
        }

        if (before != node && before.isRightAThread() && before.getRightChild() == node) {
            before.setRightChildAsThread(after == node ? before : after);
        }
        if (after != node && after.isLeftAThread() && after.getLeftChild() == node) {
            after.setLeftChildAsThread(before == node ? after : before);
        }
        if (head == node) head = after == node ? null : after;
        if (tail == node) tail = before == node ? null : before;
        numElems--;
    }

    public static BST_IndexRecord next(BST_IndexRecord node) {
        if (node.isRightAThread()) return node.getRightChild();
        node = node.getRightChild();
        while (node.hasLeftChild()) node = node.getLeftChild();
        return node;
    }

    private static BST_IndexRecord previous(BST_IndexRecord node) {
        if (node.isLeftAThread()) return node.getLeftChild();
        node = node.getLeftChild();
        while (node.hasRightChild()) node = node.getRightChild();
        return node;
    }

    private static BST_IndexRecord childInDirection(BST_IndexRecord node, int comparison) {
        if (comparison > 0) return node.hasRightChild() ? node.getRightChild() : null;
        return node.hasLeftChild() ? node.getLeftChild() : null;
    }

    public BST_IndexRecord find(String dataToFind) {
        String key = dataToFind.toLowerCase(Locale.ROOT);
        BST_IndexRecord node = rover;
        while (node != null) {
            int comparison = key.compareTo(node.getKey());
            if (comparison == 0) return node;
            node = childInDirection(node, comparison);
        }
        return null;
    }

    public BST_IndexRecord findPrevious(String dataToFind) {
        String key = dataToFind.toLowerCase(Locale.ROOT);
        BST_IndexRecord node = rover;
        BST_IndexRecord parent = null;
        while (node != null) {
            int comparison = key.compareTo(node.getKey());
            if (comparison == 0) return parent;
            parent = node;
            node = childInDirection(node, comparison);
        }
        return null;
    }

    public boolean search (String dataToSearchFor){
        if (find(dataToSearchFor) == null) return false;
        else return true;
    }

    //used in Database class to dynamically print in increasing value that is specified
    public void printIncreasing(DatabaseRecord[] myDB){
        if (this.isEmpty()){
            System.out.println("Database is empty.");
        } else {
            BST_IndexRecord printedRecord = head;
            BST_IndexRecord traversalRecord;
            while (!printedRecord.isTheTail()){
                System.out.println(myDB[printedRecord.getWhere()]);
                if (printedRecord.isRightAThread()) printedRecord = printedRecord.getRightChild();
                else {
                    traversalRecord = printedRecord.getRightChild();
                    while (!traversalRecord.isLeftAThread()) traversalRecord = traversalRecord.getLeftChild();
                    printedRecord = traversalRecord;
                }
            }
            System.out.println(myDB[printedRecord.getWhere()].toString());
        }
    }

    //used in Database class to dynamically print in decreasing value that is specified
    public void printDecreasing(DatabaseRecord[] myDB){
        if (this.isEmpty()){
            System.out.println("Database is empty.");
        } else {
            BST_IndexRecord printedRecord = tail;
            BST_IndexRecord traversalRecord;
            while (!printedRecord.isTheHead()){
                System.out.println(myDB[printedRecord.getWhere()]);
                if (printedRecord.isLeftAThread()) printedRecord = printedRecord.getLeftChild();
                else {
                    traversalRecord = printedRecord.getLeftChild();
                    while (!traversalRecord.isRightAThread()) traversalRecord = traversalRecord.getRightChild();
                    printedRecord = traversalRecord;
                }
            }
            System.out.println(myDB[printedRecord.getWhere()].toString());
        }
    }
}
