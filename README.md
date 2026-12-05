# Threaded Binary Search Tree

Java data structures coursework on indexing student records with a threaded binary search tree. The index uses predecessor and successor links to walk records in order and updates the links during insertion and deletion.

[Tree implementation](COSC311%20-%20Program%203%20-%20Adam%20Pollack/src/BST_OrderedIndex.java) · [Command-line driver](COSC311%20-%20Program%203%20-%20Adam%20Pollack/src/COSC311_Driver.java) · [Example first-name tree](COSC311%20-%20Program%203%20-%20Adam%20Pollack/bst%20first%20name.png)

Deletion preserves ascending and descending links when removing roots, leaves,
or nodes with children. The database uses the row number to remove the matching
first- and last-name entries when multiple records share a name.
Duplicate IDs are rejected before modifying any index.

Run the regression check from the repository root in PowerShell:

```powershell
javac -d build (Get-ChildItem 'COSC311 - Program 3 - Adam Pollack/src/*.java').FullName tests/ThreadedIndexTest.java
Push-Location tests
java -cp ../build ThreadedIndexTest
Pop-Location
```
