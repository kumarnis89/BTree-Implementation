import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BTreeTest {
    private BTree bTree;

    @BeforeEach
    void setUp(){
        bTree = new BTree(3);
    }

    @Test
    void testInsertAndSearchSingleKey(){
        bTree.insertToBTree(10);

        assertTrue(bTree.searchInBTree(10));
        assertFalse(bTree.searchInBTree(5));
    }

    @Test
    void testInsertMultipleKeys(){
        int[] keys = {10,20,5,6,12};

        for(int key : keys){
            bTree.insertToBTree(key);
        }

        for(int key : keys){
            assertTrue(bTree.searchInBTree(key));
        }

        assertFalse(bTree.searchInBTree(99));
    }

    @Test
    void testInsertCausingSplits(){
        int[] keys = {10,20,5,6,12,30,7,17};

        for(int key : keys){
            bTree.insertToBTree(key);
        }

        for(int key : keys){
            assertTrue(bTree.searchInBTree(key), "Key not found after split: " + key);
        }
    }

    @Test
    void testLargeNumberOfInserts(){
        int n = 1000;

        for(int i=1;i<=n;i++){
            bTree.insertToBTree(i);
        }

        for(int i=1;i<=n;i++){
            assertTrue(bTree.searchInBTree(i));
        }

        assertFalse(bTree.searchInBTree(n+1));
    }

    @Test
    void testRandomInsertionOrder(){
        int[] keys = {42, 7, 19, 3, 25, 100, 1, 8, 50};

        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        for (int key : keys) {
            assertTrue(bTree.searchInBTree(key));
        }
    }

    @Test
    void testInsertAndDeleteSingleKey(){
        int key = 5;
        bTree.insertToBTree(key);
        assertTrue(bTree.searchInBTree(5),"Key not found: " + key);

        bTree.deleteFromBTree(key);
        assertFalse(bTree.searchInBTree(key));
    }

    @Test
    void testInsertMultipleAndDeleteFromLeafNode(){
        int[] keys = {42, 7, 19, 3, 25, 100, 1, 8, 50};

        for(int key : keys){
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(42));
        bTree.deleteFromBTree(42);
        assertFalse(bTree.searchInBTree(42));
        assertTrue(bTree.searchInBTree(100));
    }

    @Test
    void testInsertMultipleAndDeleteRootKey(){
        int[] keys = {42, 7, 19, 3, 25, 100, 1, 8, 50};

        for(int key : keys){
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(19));
        bTree.deleteFromBTree(19);
        assertFalse(bTree.searchInBTree(19));
        assertTrue(bTree.searchInBTree(100));
    }

    @Test
    void testInsertMultipleAndDeleteRootNodeToDecreaseHeight(){
        int[] keys = {1,3,5,7,9,6};

        for(int key : keys){
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(3));
        bTree.deleteFromBTree(3);
        assertFalse(bTree.searchInBTree(3));

        //test merging of nodes
        assertTrue(bTree.searchInBTree(6));
        bTree.deleteFromBTree(6);
        assertFalse(bTree.searchInBTree(6));
    }

    @Test
    void testDeleteAllKeys() {
        int[] keys = {1,2,3,4,5};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        for (int key : keys) {
            bTree.deleteFromBTree(key);
        }

        for (int key : keys) {
            assertFalse(bTree.searchInBTree(key));
        }
    }

    @Test
    void testDeleteNonExistingKey() {
        int[] keys = {1, 2, 3};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        assertDoesNotThrow(() -> bTree.deleteFromBTree(100));
    }

    @Test
    void testRootCollapseAfterDeletion() {
        int[] keys = {1, 3, 5, 7, 9, 6};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        bTree.deleteFromBTree(3);
        bTree.deleteFromBTree(6);

        assertFalse(bTree.searchInBTree(3));
        assertFalse(bTree.searchInBTree(6));
    }

    @Test
    void testCascadingMerge() {
        int[] keys = {1,2,3,4,5,6,7,8,9};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        for (int i = 1; i <= 5; i++) {
            bTree.deleteFromBTree(i);
        }

        for (int i = 1; i <= 5; i++) {
            assertFalse(bTree.searchInBTree(i));
        }

        for (int i = 6; i <= 9; i++) {
            assertTrue(bTree.searchInBTree(i));
        }
    }

    @Test
    void testDeleteInternalNodeUsingSuccessor() {
        int[] keys = {10, 20, 5, 6, 12, 30, 7, 17};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(20));

        bTree.deleteFromBTree(20);

        assertFalse(bTree.searchInBTree(20));
        assertTrue(bTree.searchInBTree(30)); // successor still exists
    }

    @Test
    void testDeleteInternalNodeUsingPredecessor() {
        int[] keys = {10, 20, 5, 6, 12, 30, 7, 17};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(10));

        bTree.deleteFromBTree(10);

        assertFalse(bTree.searchInBTree(10));
        assertTrue(bTree.searchInBTree(7));   // predecessor
    }

    @Test
    void testDeleteFromLeafWithMerge() {
        int[] keys = {1, 2, 3, 4, 5};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        bTree.deleteFromBTree(1);
        bTree.deleteFromBTree(2);

        assertFalse(bTree.searchInBTree(1));
        assertFalse(bTree.searchInBTree(2));
        assertTrue(bTree.searchInBTree(3));
        assertTrue(bTree.searchInBTree(4));
        assertTrue(bTree.searchInBTree(5));
    }

    @Test
    void testDeleteFromLeafWithBorrow() {
        int[] keys = {1, 2, 3, 4};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        // Tree will have multiple leaf nodes
        assertTrue(bTree.searchInBTree(1));

        bTree.deleteFromBTree(1);

        assertFalse(bTree.searchInBTree(1));
        assertTrue(bTree.searchInBTree(2));
        assertTrue(bTree.searchInBTree(3));
        assertTrue(bTree.searchInBTree(4));
    }

    @Test
    void testDeleteFromLeafWithoutUnderflow() {
        int[] keys = {10, 20, 30};
        for (int key : keys) {
            bTree.insertToBTree(key);
        }

        assertTrue(bTree.searchInBTree(20));

        bTree.deleteFromBTree(20);

        assertFalse(bTree.searchInBTree(20));
        assertTrue(bTree.searchInBTree(10));
        assertTrue(bTree.searchInBTree(30));
    }


}
