public class BTreeSearchResult {
    BTreeNode node;
    int childIndex;

    public BTreeSearchResult(BTreeNode node, int index){
        this.node = node;
        this.childIndex = index;
    }

    public BTreeNode getNode() {
        return node;
    }

    public void setNode(BTreeNode node) {
        this.node = node;
    }

    public int getChildIndex() {
        return childIndex;
    }

    public void setChildIndex(int childIndex) {
        this.childIndex = childIndex;
    }
}
