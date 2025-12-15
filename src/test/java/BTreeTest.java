import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
