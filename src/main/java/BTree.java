/**
 * B-Tree implementation supporting insertion and search operations.
 *
 * <p>
 * This implementation follows the standard B-Tree definition with
 * minimum degree {@code t}.
 * </p>
 *
 * <ul>
 *   <li>Each node can contain at most {@code 2t - 1} keys</li>
 *   <li>Each non-root node contains at least {@code t - 1} keys</li>
 *   <li>Each internal node can have at most {@code 2t} children</li>
 *   <li>The tree remains height-balanced at all times</li>
 * </ul>
 *
 * <p>
 * This is an in-memory representation and does not include
 * disk paging, concurrency control, or persistence.
 * </p>
 */
public class BTree {

    /**
     * Root node of the B-Tree.
     * <p>
     * The root may have fewer than {@code t - 1} keys.
     * </p>
     */
    BTreeNode root;

    /**
     * Minimum degree of the B-Tree.
     * <p>
     * Determines the minimum and maximum number of keys per node.
     * Must be {@code >= 2}.
     * </p>
     */
    int t;

    /**
     * Constructs an empty B-Tree with the given minimum degree.
     *
     * @param t minimum degree of the B-Tree
     * @throws IllegalArgumentException if {@code t < 2}
     */
    public BTree(int t) {
        if (t < 2) {
            throw new IllegalArgumentException("B-Tree minimum degree must be >= 2");
        }
        this.t = t;
        this.root = new BTreeNode(t, true);
    }

    /**
     * Inserts a key into the B-Tree starting from the given root node.
     *
     * <p>
     * If the root node is full, it is split first, increasing the height
     * of the tree by one. The insertion then proceeds into a non-full node.
     * </p>
     *
     * @param root current root node
     * @param key  key to be inserted
     */
    private void insert(BTreeNode root, int key) {
        if (root.n == 2 * t - 1) {
            // Root is full; split and create a new root
            this.root = splitRoot(root);
            insertIntoNonFull(this.root, key);
        } else {
            insertIntoNonFull(root, key);
        }
    }

    /**
     * Inserts a key into a node that is guaranteed to be non-full.
     *
     * <p>
     * If the node is a leaf, the key is inserted in sorted order.
     * If the node is internal, the appropriate child is selected.
     * If that child is full, it is split before descending.
     * </p>
     *
     * @param root non-full node
     * @param key  key to be inserted
     */
    private void insertIntoNonFull(BTreeNode root, int key) {
        int i = root.n;

        // Case 1: Node is a leaf
        if (root.leaf) {
            // Shift keys to maintain sorted order
            while (i > 0 && root.keys[i - 1] > key) {
                root.keys[i] = root.keys[i - 1];
                i--;
            }
            root.keys[i] = key;
            root.n++;
        }
        // Case 2: Node is an internal node
        else {
            // Locate the child that should receive the key
            while (i > 0 && root.keys[i - 1] > key) {
                i--;
            }

            // If the chosen child is full, split it
            if (root.children[i].n == 2 * t - 1) {
                splitChild(root, i);

                // After split, decide which of the two children to descend into
                if (key > root.keys[i]) {
                    i++;
                }
            }

            insertIntoNonFull(root.children[i], key);
        }
    }

    /**
     * Splits a full root node and creates a new root.
     *
     * <p>
     * This operation increases the height of the B-Tree by one.
     * </p>
     *
     * @param root current full root node
     * @return new root node after splitting
     */
    private BTreeNode splitRoot(BTreeNode root) {
        BTreeNode newRoot = new BTreeNode(t, false);
        newRoot.children[0] = root;
        splitChild(newRoot, 0);
        return newRoot;
    }

    /**
     * Splits a full child node of a non-full parent node.
     *
     * <p>
     * The median key of the full child is promoted to the parent,
     * and the remaining keys are evenly distributed between the
     * original child and a newly created sibling node.
     * </p>
     *
     * @param root non-full parent node
     * @param x    index of the full child in {@code root.children}
     */
    private void splitChild(BTreeNode root, int x) {
        BTreeNode fullNode = root.children[x];
        BTreeNode newNode = new BTreeNode(t, fullNode.leaf);
        newNode.n = t - 1;

        // Copy the right half of keys to the new node
        for (int i = 0; i < t - 1; i++) {
            newNode.keys[i] = fullNode.keys[t + i];
        }

        // Copy the right half of children if not a leaf
        if (!fullNode.leaf) {
            for (int i = 0; i < t; i++) {
                newNode.children[i] = fullNode.children[t + i];
            }
        }

        // Reduce key count of the original full node
        fullNode.n = t - 1;

        // Shift parent's children to make space for the new node
        for (int i = root.n; i > x; i--) {
            root.children[i + 1] = root.children[i];
        }
        root.children[x + 1] = newNode;

        // Shift parent's keys and insert median key
        for (int i = root.n; i > x; i--) {
            root.keys[i] = root.keys[i - 1];
        }
        root.keys[x] = fullNode.keys[t - 1];
        root.n++;
    }

    /**
     * Searches for a key starting from the given node.
     *
     * @param root node to begin search from
     * @param key  key to search for
     * @return {@link BTreeSearchResult} if found, otherwise {@code null}
     */
    private BTreeSearchResult search(BTreeNode root, int key) {
        int i = 0;

        // Find the first key greater than or equal to the target key
        while (i < root.n && key > root.keys[i]) {
            i++;
        }

        // If the key is found in this node
        if (i < root.n && root.keys[i] == key) {
            return new BTreeSearchResult(root, i);
        }

        // If this is a leaf, the key does not exist
        if (root.leaf) {
            return null;
        }

        // Recurse into the appropriate child
        return search(root.children[i], key);
    }

    /**
     * Inserts a key into the B-Tree.
     *
     * @param key key to be inserted
     */
    public void insertToBTree(int key) {
        insert(root, key);
    }

    /**
     * Searches for a key in the B-Tree.
     *
     * @param key key to search for
     * @return {@code true} if the key exists, otherwise {@code false}
     */
    public boolean searchInBTree(int key) {
        return search(root, key) != null;
    }
}

