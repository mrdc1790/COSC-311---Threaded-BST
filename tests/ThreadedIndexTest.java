import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class ThreadedIndexTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void traverse(BST_IndexRecord node, List<BST_IndexRecord> entries,
                                 Set<BST_IndexRecord> visited) {
        if (node == null) return;
        check(visited.add(node), "Repeated node in child links");
        if (node.hasLeftChild()) traverse(node.getLeftChild(), entries, visited);
        entries.add(node);
        if (node.hasRightChild()) traverse(node.getRightChild(), entries, visited);
    }

    private static void verify(BST_OrderedIndex index, Map<Integer, String> expected) {
        List<BST_IndexRecord> entries = new ArrayList<>();
        traverse(index.getRover(), entries, new HashSet<>());
        check(entries.size() == expected.size(), "Entry count changed unexpectedly");
        check(index.isEmpty() == expected.isEmpty(), "Empty flag disagrees with live entries");
        Map<Integer, String> actual = new HashMap<>();
        for (int i = 0; i < entries.size(); i++) {
            BST_IndexRecord node = entries.get(i);
            BST_IndexRecord before = entries.get(Math.max(0, i - 1));
            BST_IndexRecord after = entries.get(Math.min(entries.size() - 1, i + 1));
            check(actual.put(node.getWhere(), node.getKey()) == null, "Duplicate row reference");
            check(before.compareTo(node) <= 0, "Entries out of order");
            check(BST_OrderedIndex.next(node) == after, "Invalid successor");
            check(!node.isLeftAThread() || node.getLeftChild() == before, "Invalid predecessor thread");
            check(index.search(node.getKey()), "Known key cannot be found");
        }
        check(actual.equals(expected), "Wrong row removed for a duplicate key");
    }

    private static void randomizedMutations() {
        Random random = new Random(311);
        for (int round = 0; round < 80; round++) {
            BST_OrderedIndex index = new BST_OrderedIndex();
            Map<Integer, String> expected = new HashMap<>();
            int nextRow = 0;
            for (int mutation = 0; mutation < 200; mutation++) {
                if (expected.isEmpty() || random.nextBoolean()) {
                    String key = "name" + random.nextInt(8);
                    index.addRecord(new BST_IndexRecord(key, nextRow));
                    expected.put(nextRow++, key);
                } else {
                    List<Integer> rows = new ArrayList<>(expected.keySet());
                    int row = rows.get(random.nextInt(rows.size()));
                    index.deleteRecord(expected.remove(row), row);
                }
                index.deleteRecord("missing");
                verify(index, expected);
            }
        }
    }

    private static void databaseSlotReuse() {
        Database database = new Database();
        int root = database.find("00020");
        int sharedName = database.find("00010");
        check(root >= 0 && sharedName >= 0 && root != sharedName, "Fixture rows missing");
        check(database.deleteRecord("99999") == -1, "Missing ID changed the database");
        check(database.getDeletedIndex().isEmpty(), "Missing ID added a bogus free slot");
        check(database.deleteRecord("20") == root, "Root ID wasn't removed");
        check(database.find("00020") == -1 && database.getDatabaseRecord(root) == null, "Old row remains");
        check(database.getFirstNameIndex().find("Taylor").getWhere() == sharedName, "Wrong Taylor removed");
        check(database.getLastNameIndex().find("Reed").getWhere() == sharedName, "Wrong Reed removed");
        database.insert("40", "Cameron", "Hill");
        check(database.find("00040") == root, "Free row wasn't reused");
        check(database.getNumElems() == 3, "Incorrect active record count");
        database.insert("00040", "Other", "Person");
        check(database.getNumElems() == 3, "Duplicate ID consumed another row");
        check(!database.getFirstNameIndex().search("Other"), "Duplicate ID changed a name index");
        check(database.deleteRecord("40") == root && database.find("00040") == -1,
              "Duplicate ID survived deletion");
    }

    public static void main(String[] args) {
        randomizedMutations();
        databaseSlotReuse();
        System.out.println("Threaded index checks passed.");
    }
}
