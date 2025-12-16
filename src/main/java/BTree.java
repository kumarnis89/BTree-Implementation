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

    public void deleteFromBTree(int key){
        deleteInBTree(this.root, key);

        // if key has been moved or deleted and node has just one child,
        // Make the child root
        if(this.root.n==0 && !root.leaf){
            this.root = this.root.children[0];
        }
    }

    private void deleteInBTree(BTreeNode currentNode, int key) {
        if(currentNode==null) return;
        int i=0;
        while(i<currentNode.n && currentNode.keys[i]<key){
            i++;
        }
        // If key is part of current node, it can be leaf node or internal node
        if(i<currentNode.n && currentNode.keys[i]==key){
            if(currentNode.leaf){
                deleteFromLeaf(currentNode,i);
            }
            else{
                /*
                delete the key from current internal node guaranteeing minimum degree
                X.key(i) = key, so before we delete the ith key from X, we need to arrange the children
                BTree gives us guarantee that X.ci and x.c(i+1) will have minimum (t-1) keys
                So if left child has at least t keys, then we can replace the key to be deleted with left child predecessor
                If left child has (t-1) keys and right child has at least t keys, then the key to be deleted can be replaced with
                next successor from right child. recursively delete the predecessor/successor
                */
                if(currentNode.children[i].n>=t){
                    // replace key to be deleted with predecessor
                    int predecessor = getPredecessor(currentNode,i);
                    currentNode.keys[i] = predecessor;
                    deleteInBTree(currentNode.children[i], predecessor);
                }
                else if(currentNode.children[i+1].n>=t){
                    //replace key to delete with successor
                    int successor = getSuccessor(currentNode,i+1);
                    currentNode.keys[i] = successor;
                    deleteInBTree(currentNode.children[i+1], successor);
                }
                else{
                    //if neither children has at least t keys means both have (t-1) keys
                    // in this case merge currentNode.keys[i], children[i] and children[i+1] and then
                    // delete key recursively.
                    mergeNodes(currentNode,i);
                    deleteInBTree(currentNode.children[i], key);
                }
            }
        }
        else{
            //search arrives at an internal node that does not have key in it
            //Before descending, make sure child has at least t keys
            // We are descending into currentNode.children[i]
            if(!currentNode.leaf && currentNode.children[i].n==t-1){
                if(i>0 && currentNode.children[i-1].n>=t){
                    borrowFromPreviousSibling(currentNode,i);
                    deleteInBTree(currentNode.children[i], key);
                }
                else if(i<currentNode.n && currentNode.children[i+1].n>=t){
                    borrowFromNextSibling(currentNode,i);
                    deleteInBTree(currentNode.children[i], key);
                }
                else{
                    // if there is no sibling with surplus keys, merge the node
                    mergeNodes(currentNode,i);
                    deleteInBTree(currentNode.children[i], key);
                }
            }
            else{
                //good to descend
                deleteInBTree(currentNode.children[i], key);
            }
        }
    }

    private void borrowFromNextSibling(BTreeNode currentNode, int idx) {
        BTreeNode child = currentNode.children[idx];
        BTreeNode sibling = currentNode.children[idx+1];

        //copy node from parent node and child from next sibling
        child.keys[t-1] = currentNode.keys[idx];
        if(!sibling.leaf) child.children[t] = sibling.children[0];
        //Move one element from next sibling to the parent node
        currentNode.keys[idx] = sibling.keys[0];
        //shift all keys and children to left by 1 position
        for(int i=0;i<sibling.n-1;i++){
            sibling.keys[i] = sibling.keys[i+1];
        }

        if(!sibling.leaf){
            for(int i=0;i<sibling.n;i++){
                sibling.children[i] = sibling.children[i+1];
            }
        }

        child.n++;
        sibling.n--;
    }

    private void borrowFromPreviousSibling(BTreeNode currentNode, int idx) {
        BTreeNode child = currentNode.children[idx];
        BTreeNode sibling = currentNode.children[idx-1];

        //shift all keys and children to the right by one position
        for(int i=child.n;i>=0;i--){
            child.keys[i+1] = child.keys[i];
        }
        if(!child.leaf){
            for(int i=child.n+1;i>0;i--){
                child.children[i] = child.children[i-1];
            }
        }

        //copy one key from parent node and child from prev sibling
        child.keys[0] = currentNode.keys[idx-1];
        if(!child.leaf) child.children[0] = sibling.children[sibling.n];

        //update key in parent node
        currentNode.keys[idx-1] = sibling.keys[sibling.n-1];

        child.n++;
        sibling.n--;
    }

    private void mergeNodes(BTreeNode currentNode, int idx) {
        BTreeNode child = currentNode.children[idx];
        BTreeNode sibling = currentNode.children[idx+1];

        child.keys[t-1] = currentNode.keys[idx];
        // copy all keys from sibling node
        for(int i=0;i<sibling.n;i++){
            child.keys[i+t] = sibling.keys[i];
        }
        //copy all children from sibling if not a leaf node
        if(!child.leaf){
            for(int i=0;i<=sibling.n;i++){
                child.children[t+i] = sibling.children[i];
            }
        }

        //shift all the keys to the left by 1 position
        for(int i=idx+1;i<currentNode.n;i++){
            currentNode.keys[i-1] = currentNode.keys[i];
        }

        //shift children to the left by 1 position
        for(int i=idx+2;i<=currentNode.n;i++){
            currentNode.children[i-1] = currentNode.children[i];
        }

        child.n+= sibling.n+1;
        currentNode.n--;
    }

    private int getSuccessor(BTreeNode currentNode, int i) {
        BTreeNode curr = currentNode.children[i];
        while(!curr.leaf){
            curr = curr.children[0];
        }
        return curr.keys[0];
    }

    private int getPredecessor(BTreeNode currentNode, int i) {
        BTreeNode curr = currentNode.children[i];
        while(!curr.leaf){
            curr = curr.children[curr.n];
        }
        return curr.keys[curr.n-1];
    }

    private void deleteFromLeaf(BTreeNode currentNode, int idx) {
        int i = idx+1;
        while(i<currentNode.n){
            currentNode.keys[i-1] = currentNode.keys[i];
            i++;
        }
        currentNode.n--;
    }
}

