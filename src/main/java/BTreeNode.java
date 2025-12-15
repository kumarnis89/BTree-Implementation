public class BTreeNode {
    int[] keys;
    int t;
    BTreeNode[] children;
    int n;
    boolean leaf;

    public BTreeNode(int t, boolean leaf){
        this.t = t;
        this.leaf = leaf;
        keys = new int[2*t-1];
        children = new BTreeNode[2*t];
        this.n = 0;
    }
}
